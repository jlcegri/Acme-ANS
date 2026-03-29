/*
 * SquadStructureBean.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.components.beans;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import acme.client.components.basis.AbstractRealm;
import acme.client.components.basis.AbstractRole;
import acme.client.components.basis.AbstractSquad;
import acme.client.helpers.CollectionHelper;

public class SquadStructureBean {

	// Internal state ---------------------------------------------------------

	private Map<Class<? extends AbstractSquad>, Set<Class<? extends AbstractRole>>>	squadRoleMap;
	private Map<Class<? extends AbstractRole>, Set<Class<? extends AbstractSquad>>>	roleSquadMap;

	// Constructors -----------------------------------------------------------


	public SquadStructureBean() {
		this.squadRoleMap = new HashMap<Class<? extends AbstractSquad>, Set<Class<? extends AbstractRole>>>();
		this.roleSquadMap = new HashMap<Class<? extends AbstractRole>, Set<Class<? extends AbstractSquad>>>();
	}

	// Business methods -------------------------------------------------------

	public void addSquad(final Class<? extends AbstractSquad> squad, final Set<Class<? extends AbstractRole>> roles) {
		assert squad != null && !this.isRegistered(squad);
		assert !CollectionHelper.someNull(roles);

		this.squadRoleMap.put(squad, roles);

		for (Class<? extends AbstractRole> role : roles) {
			Set<Class<? extends AbstractSquad>> squadSet;

			squadSet = this.roleSquadMap.computeIfAbsent(role, (k) -> new HashSet<Class<? extends AbstractSquad>>());
			squadSet.add(squad);
		}
	}

	public <T extends AbstractRealm> boolean isRegistered(final Class<T> realm) {
		assert realm != null;

		boolean result;

		result = this.squadRoleMap.containsKey(realm) || //
			this.roleSquadMap.containsKey(realm);

		return result;
	}

	public Set<Class<? extends AbstractSquad>> getSquads(final Class<? extends AbstractRole> role) {
		assert role != null;

		Set<Class<? extends AbstractSquad>> result;

		if (this.roleSquadMap.containsKey(role))
			result = this.roleSquadMap.get(role);
		else
			result = Collections.emptySet();

		return result;
	}

	public Set<Class<? extends AbstractRole>> getRoles(final Class<? extends AbstractSquad> squad) {
		assert squad != null && this.isRegistered(squad);

		Set<Class<? extends AbstractRole>> result;

		result = this.squadRoleMap.get(squad);

		return result;
	}

}
