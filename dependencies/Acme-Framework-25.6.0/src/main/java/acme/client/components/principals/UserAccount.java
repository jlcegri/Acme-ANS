/*
 * UserAccount.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.client.components.principals;

import java.util.Collection;
import java.util.Iterator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Lob;
import javax.persistence.Transient;
import javax.validation.Valid;

import acme.client.components.basis.AbstractEntity;
import acme.client.components.basis.AbstractRealm;
import acme.client.components.mappings.Automapped;
import acme.client.components.validation.Mandatory;
import acme.client.components.validation.ValidString;
import acme.client.helpers.SpringHelper;
import acme.client.helpers.StringHelper;
import acme.internals.helpers.PasswordHelper;
import acme.internals.helpers.ReflectionHelper;
import acme.internals.repositories.AuthenticationRepository;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class UserAccount extends AbstractEntity {

	// Serialisation version --------------------------------------------------

	private static final long	serialVersionUID	= 1L;

	// Attributes -------------------------------------------------------------

	@Mandatory
	@ValidString(min = 5, max = 60)
	@Column(nullable = false, unique = true)
	private String				username;

	@Mandatory
	@ValidString(min = 5, max = 60)
	@Column(nullable = false, unique = false)
	private String				password;


	public String getPassword() {
		return this.password;
	}

	public void setPassword(final String password) {
		assert StringHelper.isBlank(password) || !PasswordHelper.isEncoded(password);

		if (!StringHelper.isBlank(password))
			this.password = PasswordHelper.encode(password);
	}


	@Mandatory
	// HINT: Can't use @Valid due to a bug in Hibernate's annotation processor. 
	@Automapped
	private boolean				enabled;

	@Mandatory
	@Valid
	@Lob
	@Column(columnDefinition = "blob")
	private DefaultUserIdentity	identity;

	// Derived attributes -----------------------------------------------------


	@Transient
	public boolean isAnonymous() {
		boolean result;

		result = this.username.equals("anonymous");

		return result;
	}

	@Transient
	public boolean isAuthenticated() {
		boolean result;

		result = !this.username.equals("anonymous");

		return result;
	}

	@Transient
	public Collection<AbstractRealm> getRealms() {
		Collection<AbstractRealm> result;
		AuthenticationRepository repository;

		repository = SpringHelper.getBean(AuthenticationRepository.class);
		result = repository.findRealmsByUserAccountId(this.getId());

		return result;
	}

	// Business methods -------------------------------------------------------

	@Transient
	public <T extends AbstractRealm> boolean hasRealmOfType(final Class<T> realm) {
		assert realm != null;

		boolean result;
		Collection<AbstractRealm> realms;
		Iterator<AbstractRealm> iterator;
		AbstractRealm next;

		result = false;
		realms = this.getRealms();
		iterator = realms.iterator();
		while (!result && iterator.hasNext()) {
			next = iterator.next();
			result = ReflectionHelper.isAssignable(realm, next.getClass());
		}

		return result;
	}

	@Transient
	@SuppressWarnings("unchecked")
	public <T extends AbstractRealm> T getRealmOfType(final Class<T> realm) {
		assert realm != null && this.hasRealmOfType(realm);

		T result;
		Collection<AbstractRealm> realms;
		Iterator<AbstractRealm> iterator;
		AbstractRealm next;

		result = null;
		realms = this.getRealms();
		iterator = realms.iterator();
		while (result == null && iterator.hasNext()) {
			next = iterator.next();
			result = next.getClass().equals(realm) ? (T) next : null;
		}

		return result;
	}

	public void addRealm(final AbstractRealm realm) {
		assert realm != null && !this.hasRealmOfType(realm.getClass());

		AuthenticationRepository repository;

		realm.setUserAccount(this);

		repository = SpringHelper.getBean(AuthenticationRepository.class);
		repository.save(realm);
	}

}
