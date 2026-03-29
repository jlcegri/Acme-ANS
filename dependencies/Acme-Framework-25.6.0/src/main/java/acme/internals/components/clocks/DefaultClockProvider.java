/*
 * DefaultClockProvider.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.components.clocks;

import java.time.Clock;

import javax.validation.ClockProvider;

import org.springframework.stereotype.Component;

import acme.client.helpers.SpringHelper;

@Component
public class DefaultClockProvider implements ClockProvider {

	// Constructors -----------------------------------------------------------

	protected DefaultClockProvider() {
	}

	// Singleton --------------------------------------------------------------


	public static final DefaultClockProvider	INSTANCE	= new DefaultClockProvider();

	// Internal state ---------------------------------------------------------

	private static AbstractClock				backbone;

	// ClockProvider interface ------------------------------------------------


	@Override
	public Clock getClock() {
		Clock result;

		if (DefaultClockProvider.backbone == null)
			if (SpringHelper.isRunningOn("production"))
				DefaultClockProvider.backbone = new RealTimeClock();

			else
				DefaultClockProvider.backbone = new SimulatedClock();
		result = DefaultClockProvider.backbone;

		return result;
	}

}
