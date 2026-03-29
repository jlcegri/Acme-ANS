/*
 * Launcher.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme;

import java.util.List;
import java.util.Locale;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Options;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.util.Assert;
import org.springframework.web.context.WebApplicationContext;

import acme.client.helpers.CollectionHelper;
import acme.client.helpers.MomentHelper;
import acme.client.helpers.RandomHelper;
import acme.client.helpers.SpringHelper;
import acme.client.helpers.StringHelper;
import acme.internals.components.database.DatabaseInquirer;
import acme.internals.components.database.DatabasePopulator;
import acme.internals.helpers.ConsoleHelper;
import acme.internals.helpers.ReflectionHelper;
import acme.internals.helpers.ThrowableHelper;
import acme.internals.testing.TesterAnalyser;
import acme.internals.testing.TesterReplayer;
import lombok.CustomLog;

@SpringBootApplication
@CustomLog
public class Launcher extends SpringBootServletInitializer {

	// Command-line entry point -----------------------------------------------

	public static void main(final String... argv) {
		assert !CollectionHelper.someNull(argv);

		CommandLine commandLine;
		ConfigurableApplicationContext context;
		String message;

		context = null;
		try {
			Launcher.setSystemProperties(false);
			commandLine = Launcher.parseArguments(argv);
			Launcher.setProfiles(commandLine);
			context = Launcher.startSpring();
			Launcher.logContextInformation();
			SpringHelper.initialise(context);
			MomentHelper.initialise();
			RandomHelper.initialise();
			Launcher.logger.info("Current moment is {}.", MomentHelper.getCurrentMoment().toString());
			Launcher.logger.info("Current random seed is {}.", RandomHelper.getSeed());
			Launcher.launchWorker(commandLine, context);
		} catch (final Throwable oops) {
			message = ThrowableHelper.toString(oops);
			Launcher.logger.error(message);
			Launcher.logger.debug("The log might provide further details.");
			Launcher.exit(context);
		}
	}

	private static void setSystemProperties(final boolean headless) {
		System.setProperty("java.awt.headless", String.valueOf(headless));
		System.setProperty("file.encoding", "UTF-8");
	}

	// Application server entry point ------------------------------------------

	// HINT: the support to get started within an application server was discontinued.
	// HINT+ The code is preserved here just in case it is continued in future, but not 
	// HINT+ guaranteed to work well at all. 

	@Override
	public void onStartup(final ServletContext servletContext) throws ServletException {
		assert servletContext != null;

		Object root;
		ConfigurableApplicationContext context;

		Launcher.setSystemProperties(true);
		Launcher.setProfiles("production", "application#run");
		super.onStartup(servletContext);
		Launcher.logContextInformation();
		root = servletContext.getAttribute(WebApplicationContext.ROOT_WEB_APPLICATION_CONTEXT_ATTRIBUTE);
		assert root instanceof ConfigurableApplicationContext;
		context = (ConfigurableApplicationContext) root;
		SpringHelper.initialise(context);
		MomentHelper.initialise();
		RandomHelper.initialise();
		Launcher.logger.debug("Starting servlet...");
	}

	@Override
	protected SpringApplicationBuilder configure(final SpringApplicationBuilder builder) {
		assert builder != null;

		SpringApplicationBuilder result;

		result = builder.sources(Launcher.class);

		return result;
	}

	// Business methods -------------------------------------------------------

	public static void reset(final boolean createSchema, final String descriptor) {
		assert !StringHelper.isBlank(descriptor) && StringHelper.anyOf(descriptor, "none|initial|sample");

		DatabasePopulator populator;

		Launcher.logger.info( //
			"Resetting application ({}, populate {}, reset clock, reset randomiser).", //
			createSchema ? "create schema" : "clear schema", descriptor);

		MomentHelper.reset();
		RandomHelper.reset();

		Launcher.logger.debug("Populating database.");
		populator = SpringHelper.getBean(DatabasePopulator.class);
		populator.populate(createSchema, descriptor);

		MomentHelper.reset();
		RandomHelper.reset();
	}

	public static void inquire() {
		DatabaseInquirer databaseInquirer;

		databaseInquirer = SpringHelper.getBean(DatabaseInquirer.class);
		databaseInquirer.run();
	}

	public static void replay() {
		final String ROOT = "./src/test/resources/";
		TesterReplayer replayer;

		ConsoleHelper.readLine("Hit ENTER when ready to replay...", true);

		Launcher.reset(true, "none");
		replayer = SpringHelper.getBean(TesterReplayer.class);
		replayer.replay(ROOT, "safe");
		replayer.replay(ROOT, "hack");
	}

	public static void analyse() {
		TesterAnalyser gui;

		gui = SpringHelper.getBean(TesterAnalyser.class);
		gui.run();
	}

	public static void exit(final ApplicationContext context) {
		// HINT: context can be null

		int status;

		status = context == null ? 1 : SpringApplication.exit(context);
		Launcher.logger.info("Exiting application with status {}.", status);
		if (status != 0)
			Launcher.logger.info("The log might provide further details.");
		if (context == null) {
			Launcher.sanityPause();
			System.exit(status);
		}
	}

	// Ancillary methods ------------------------------------------------------

	private static CommandLine parseArguments(final String[] argv) {
		assert argv != null;

		CommandLine result;
		String[] validPlatforms, validTasks;
		Options options;
		CommandLineParser parser;
		String platform, task;

		validPlatforms = new String[] {
			"development", "testing", "production"
		};
		validTasks = new String[] {
			"application#run", "populator#initial", "populator#sample", "populator#inquire", //
			"tester#record", "tester#replay", "tester#analyse",
		};

		options = new Options();
		options.addOption("p", "platform", true, "sets an execution platform");
		options.addOption("t", "task", true, "executes a task");

		try {
			parser = new DefaultParser();
			result = parser.parse(options, argv);

			platform = (String) result.getParsedOptionValue("p");
			Assert.state(ArrayUtils.contains(validPlatforms, platform), "Wrong platform");

			task = (String) result.getParsedOptionValue("t");
			Assert.state(ArrayUtils.contains(validTasks, task), "Wrong task");
		} catch (final Throwable oops) {
			result = null;
			Launcher.showUsage(argv);
		}

		return result;
	}

	private static ConfigurableApplicationContext startSpring() {
		ConfigurableApplicationContext result;

		long startTime, endTime;
		double elapsedTime;
		String[] argv;

		startTime = System.currentTimeMillis();
		{
			argv = new String[] {
				"-Dspring.config.name=application,platform,task"
			};
			result = SpringApplication.run(Launcher.class, argv);
		}
		endTime = System.currentTimeMillis();
		elapsedTime = (endTime - startTime) / 1000.00;
		Launcher.logger.info("Starting the Spring Framework up took {} seconds.", elapsedTime);

		return result;
	}

	private static void setProfiles(final CommandLine commandLine) {
		assert commandLine != null;

		String platform, task;

		platform = commandLine.getOptionValue("platform");
		task = commandLine.getOptionValue("task");

		Launcher.setProfiles(platform, task);
	}

	private static void setProfiles(final String platform, final String task) {
		assert !StringHelper.isBlank(platform);
		assert !StringHelper.isBlank(task);

		Locale locale;
		String worker, profiles;

		locale = Locale.of("en");
		Locale.setDefault(locale);

		worker = task.replaceFirst("#.*$", "");
		profiles = String.format("%s,%s,%s", platform, worker, task);
		System.setProperty("spring.config.name", "application,platform,task");
		System.setProperty("spring.profiles.active", profiles);

		if (task.startsWith("tester#"))
			System.setProperty("server.servlet.initial-query", "?debug=true&locale=en");
		else
			System.setProperty("server.servlet.initial-query", "");
	}

	private static void launchWorker(final CommandLine commandLine, final ConfigurableApplicationContext context) {
		assert commandLine != null;
		assert context != null;

		long startTime, endTime;
		double elapsedTime;
		String platform, task;

		startTime = System.currentTimeMillis();
		{
			platform = commandLine.getOptionValue("platform");
			task = commandLine.getOptionValue("task");
			Launcher.logger.info("Launching {} in your {} platform. Please, wait.", task, platform);
			switch (task) {
			case "application#run":
				break;
			case "tester#replay":
				Launcher.replay();
				break;
			case "tester#analyse":
				Launcher.analyse();
				break;
			case "populator#initial":
				Launcher.reset(true, "initial");
				break;
			case "populator#sample", "tester#record":
				Launcher.reset(true, "sample");
				break;
			case "populator#inquire":
				Launcher.inquire();
				break;
			default:
				assert false;
			}
		}
		endTime = System.currentTimeMillis();
		elapsedTime = (endTime - startTime) / 1000.00;

		Launcher.logger.info("Launching {} took {} seconds. Ready.", task, elapsedTime);

		switch (task) {
		case "application#run":
			break;
		case "tester#record":
			break;
		case "tester#replay", "tester#analyse":
			Launcher.exit(context);
			break;
		case "populator#initial", "populator#sample", "populator#inquire":
			Launcher.exit(context);
			break;
		default:
			assert false;
		}
	}

	private static void logContextInformation() {
		List<String> classPathEntries;
		List<BeanDefinition> entities;

		classPathEntries = ReflectionHelper.findClassPathEntries();
		for (final String entry : classPathEntries)
			Launcher.logger.trace("Found classpath entry '{}'", entry);

		entities = ReflectionHelper.findEntities();
		for (final BeanDefinition entity : entities)
			Launcher.logger.trace("Found entity class '{}", entity.getBeanClassName());
	}

	private static void showUsage(final String[] argv) {
		System.err.println("");
		System.err.println(StringHelper.toString(argv, "Invalid arguments: ", " ", ""));
		System.err.println("");
		System.err.println("Usage: Launcher (--platform <p>)? (--task <t>)?");
		System.err.println("");
		System.err.println("Available platforms:");
		System.err.println("");
		System.err.println("development         development platform (default)");
		System.err.println("production          production platform");
		System.err.println("testing             testing platform");
		System.err.println("");
		System.err.println("Available tasks:");
		System.err.println("");
		System.err.println("application#run     runs application in normal mode (default)");
		System.err.println("populator#inquire   opens a shell to query the database");
		System.err.println("populator#initial   populates the database with initial data");
		System.err.println("populator#sample    populates the database with sample data");
		System.err.println("tester#record       runs application in recording mode");
		System.err.println("tester#replay       replays the existing trace logs");
		System.err.println("tester#analyse      opens a shell to analyse test cases");
		System.err.println("");
		Launcher.exit(null);
	}

	private static void sanityPause() {
		try {
			// HINT: note that calling MomentHelper::sleep is not safe here.  If Spring fails to 
			// HINT+ load properly, then calling that method would result in an additional spurious
			// HINT+ exception.  Allowing the current thread to sleep for a while is way safer.
			Thread.sleep(2500);
		} catch (final InterruptedException oops) {
			;
		}
	}

}
