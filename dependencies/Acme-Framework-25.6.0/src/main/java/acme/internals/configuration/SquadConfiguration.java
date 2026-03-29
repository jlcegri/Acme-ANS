/*
 * SquadConfiguration.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.configuration;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import acme.client.components.basis.AbstractRole;
import acme.client.components.basis.AbstractSquad;
import acme.internals.components.beans.SquadStructureBean;
import acme.internals.helpers.ReflectionHelper;

@Configuration
public class SquadConfiguration {

	// Constructor ------------------------------------------------------------

	protected SquadConfiguration() {
	}

	// Beans ------------------------------------------------------------------

	@Bean
	public SquadStructureBean squadStructure() {
		SquadStructureBean result;
		List<BeanDefinition> squadDefinitions;
		String clazzName;
		AbstractSquad squad;
		Set<Class<? extends AbstractRole>> members;

		result = new SquadStructureBean();

		squadDefinitions = ReflectionHelper.findSquads();
		for (BeanDefinition squadDefinition : squadDefinitions) {
			clazzName = squadDefinition.getBeanClassName();
			squad = ReflectionHelper.instantiateClazz(clazzName, AbstractSquad.class);
			members = squad.getMembers();
			result.addSquad(squad.getClass(), members);
		}

		return result;
	}

}
