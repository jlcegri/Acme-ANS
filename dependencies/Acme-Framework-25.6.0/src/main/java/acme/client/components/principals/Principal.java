/*
 * Principal.java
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

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import acme.client.components.basis.AbstractRealm;
import acme.client.helpers.CollectionHelper;
import acme.client.helpers.StringHelper;
import lombok.ToString;

@ToString(of = {
	"username", "realms", "activeRealm"
})
public class Principal implements UserDetails {

	// Serialisation version --------------------------------------------------

	private static final long									serialVersionUID	= 1L;

	// Internal state ---------------------------------------------------------

	private String												username;
	private String												password;
	private boolean												enabled;
	private Map<Class<? extends AbstractRealm>, AbstractRealm>	realms;
	private Class<? extends AbstractRealm>						activeRealm;
	private Collection<GrantedAuthority>						grantedAuthorities;
	private int													accountId;

	// Constructors -----------------------------------------------------------


	public Principal() {
		this.username = "*";
		this.password = "*";
		this.enabled = false;
		this.realms = new HashMap<Class<? extends AbstractRealm>, AbstractRealm>();
		this.activeRealm = null;
		this.grantedAuthorities = new ArrayList<GrantedAuthority>();
		this.accountId = 0;
	}

	// UserDetails interface --------------------------------------------------

	@Override
	public String getUsername() {
		return this.username;
	}

	public void setUsername(final String username) {
		assert !StringHelper.isBlank(username);

		this.username = username;
	}

	@Override
	public String getPassword() {
		return this.password;
	}

	public void setPassword(final String password) {
		assert !StringHelper.isBlank(password);

		this.password = password;
	}

	@Override
	public boolean isEnabled() {
		return this.enabled;
	}

	public void setEnabled(final boolean enabled) {
		this.enabled = enabled;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public Collection<GrantedAuthority> getAuthorities() {
		return this.grantedAuthorities;
	}

	// Account management -----------------------------------------------------

	public int getAccountId() {
		return this.accountId;
	}

	public void setAccountId(final int accountId) {
		assert accountId != 0;

		this.accountId = accountId;
	}

	public boolean isAnonymous() {
		boolean result;

		result = this.username.equals("anonymous");

		return result;
	}

	public boolean isAuthenticated() {
		boolean result;

		result = !this.username.equals("anonymous");

		return result;
	}

	// Realm management -------------------------------------------------------

	public Collection<AbstractRealm> getRealms() {
		Collection<AbstractRealm> result;

		result = this.realms.values();

		return result;
	}

	public void setRealms(final Collection<AbstractRealm> realms) {
		assert !CollectionHelper.someNull(realms);

		String name;
		GrantedAuthority authority;

		for (final AbstractRealm realm : realms) {
			this.realms.put(realm.getClass(), realm);

			name = String.format("ROLE_%s", realm.getClass().getSimpleName());
			authority = new SimpleGrantedAuthority(name);
			this.grantedAuthorities.add(authority);
		}
	}

	public boolean hasRealm(final AbstractRealm realm) {
		assert realm != null;

		boolean result;

		result = this.realms.containsValue(realm);

		return result;
	}

	public boolean hasRealmOfType(final Class<? extends AbstractRealm> realm) {
		assert realm != null;

		boolean result;

		result = this.realms.containsKey(realm);

		return result;
	}

	public AbstractRealm getRealmOfType(final Class<? extends AbstractRealm> realm) {
		assert realm != null && this.hasRealmOfType(realm);

		AbstractRealm result;

		result = this.realms.get(realm);

		return result;
	}

	public AbstractRealm getActiveRealm() {
		AbstractRealm result;

		assert this.activeRealm != null;
		result = this.realms.get(this.activeRealm);
		assert result != null;

		return result;
	}

	public void setActiveRealmOfType(final Class<? extends AbstractRealm> realm) {
		assert realm != null && this.hasRealmOfType(realm);

		this.activeRealm = realm;
	}

}
