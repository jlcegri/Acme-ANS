/*
 * AuthenticationService.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.services;

import java.util.ArrayList;
import java.util.Collection;

import javax.transaction.Transactional;
import javax.transaction.Transactional.TxType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import acme.client.components.basis.AbstractRealm;
import acme.client.components.principals.Anonymous;
import acme.client.components.principals.Any;
import acme.client.components.principals.Authenticated;
import acme.client.components.principals.Principal;
import acme.client.components.principals.UserAccount;
import acme.internals.repositories.AuthenticationRepository;;

@Service
@Transactional(TxType.SUPPORTS)
public class AuthenticationService implements UserDetailsService {

	// Internal state ---------------------------------------------------------

	@Autowired
	private AuthenticationRepository authenticationRepository;

	// Business methods -------------------------------------------------------


	@Override
	public UserDetails loadUserByUsername(final String username) throws UsernameNotFoundException {
		// HINT: username can be null

		Principal result;
		UserAccount userAccount;
		Collection<AbstractRealm> realms;
		Any anyRole;
		Authenticated authenticatedRole;

		userAccount = this.authenticationRepository.findUserAccountByUsername(username);
		if (userAccount == null)
			throw new UsernameNotFoundException(username);

		realms = new ArrayList<AbstractRealm>();
		realms.addAll(userAccount.getRealms());

		anyRole = new Any();
		anyRole.setUserAccount(userAccount);
		realms.add(anyRole);

		if (userAccount.isAuthenticated()) {
			assert !userAccount.hasRealmOfType(Authenticated.class);
			authenticatedRole = new Authenticated();
			authenticatedRole.setUserAccount(userAccount);
			realms.add(authenticatedRole);
		}

		result = new Principal();
		result.setUsername(userAccount.getUsername());
		result.setPassword(userAccount.getPassword());
		result.setEnabled(userAccount.isEnabled());
		result.setRealms(realms);
		if (userAccount.isAuthenticated())
			result.setActiveRealmOfType(Authenticated.class);
		else
			result.setActiveRealmOfType(Anonymous.class);

		result.setAccountId(userAccount.getId());

		return result;
	}

}
