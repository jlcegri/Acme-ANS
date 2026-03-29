/*
 * AnonymousUserAccountCreateService.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.client.features.anonymous.userAccount;

import org.springframework.beans.factory.annotation.Autowired;

import acme.client.components.basis.AbstractRealm;
import acme.client.components.models.Dataset;
import acme.client.components.principals.Anonymous;
import acme.client.components.principals.DefaultUserIdentity;
import acme.client.components.principals.UserAccount;
import acme.client.services.AbstractGuiService;
import acme.client.services.GuiService;
import acme.internals.helpers.UserIdentityHelper;

@GuiService
public class AnonymousUserAccountCreateService extends AbstractGuiService<Anonymous, UserAccount> {

	// Internal state ---------------------------------------------------------

	@Autowired
	private AnonymousUserAccountRepository repository;

	// AbstractGuiService interface -------------------------------------------


	@Override
	public void authorise() {
		super.getResponse().setAuthorised(true);
	}

	@Override
	public void load() {
		UserAccount userAccount;
		DefaultUserIdentity identity;

		userAccount = new UserAccount();
		userAccount.setEnabled(true);
		identity = UserIdentityHelper.createBlankIdentity();
		userAccount.setIdentity(identity);

		super.getBuffer().addData(userAccount);
	}

	@Override
	public void bind(final UserAccount userAccount) {
		String[] properties;

		properties = UserIdentityHelper.computeProperties("username", "password");
		super.bindObject(userAccount, properties);
	}

	@Override
	public void validate(final UserAccount userAccount) {
		boolean isDuplicated, isAccepted, isMatching;
		String password, confirmation;
		int passwordLength;

		isDuplicated = this.repository.findUserAccountByUsername(userAccount.getUsername()) != null;
		super.state(!isDuplicated, "username", "anonymous.user-account.form.error.duplicated");

		passwordLength = super.getRequest().getData("password", String.class).length();
		super.state(passwordLength >= 5 && passwordLength <= 60, "password", "acme.validation.length.message", 5, 60);

		isAccepted = this.getRequest().getData("accept", boolean.class);
		super.state(isAccepted, "accept", "anonymous.user-account.form.error.must-accept");

		password = this.getRequest().getData("password", String.class);
		confirmation = this.getRequest().getData("confirmation", String.class);
		isMatching = password.equals(confirmation);
		super.state(isMatching, "confirmation", "anonymous.user-account.form.error.confirmation-no-match");
	}

	@Override
	public void perform(final UserAccount userAcount) {
		this.repository.save(userAcount);
		for (final AbstractRealm realm : userAcount.getRealms())
			if (!realm.isVirtual())
				this.repository.save(realm);
	}

	@Override
	public void unbind(final UserAccount userAccount) {
		Dataset dataset;
		String[] properties;

		properties = UserIdentityHelper.computeProperties("username");
		dataset = super.unbindObject(userAccount, properties);

		if (super.getRequest().getMethod().equals("POST")) {
			dataset.put("password", super.getRequest().getData("password", String.class));
			dataset.put("confirmation", super.getRequest().getData("confirmation", String.class));
			dataset.put("accept", super.getRequest().getData("accept", boolean.class));
		} else {
			dataset.put("password", "");
			dataset.put("confirmation", "");
			dataset.put("accept", "false");
		}

		super.getResponse().addData(dataset);
	}

}
