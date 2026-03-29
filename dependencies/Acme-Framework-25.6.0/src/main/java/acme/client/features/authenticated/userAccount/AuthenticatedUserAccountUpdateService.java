/*
 * AuthenticatedUserAccountUpdateService.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.client.features.authenticated.userAccount;

import org.springframework.beans.factory.annotation.Autowired;

import acme.client.components.models.Dataset;
import acme.client.components.principals.Authenticated;
import acme.client.components.principals.UserAccount;
import acme.client.helpers.PrincipalHelper;
import acme.client.services.AbstractGuiService;
import acme.client.services.GuiService;
import acme.internals.helpers.UserIdentityHelper;

@GuiService
public class AuthenticatedUserAccountUpdateService extends AbstractGuiService<Authenticated, UserAccount> {

	// Internal state ---------------------------------------------------------

	@Autowired
	private AuthenticatedUserAccountRepository repository;

	// AbstractGuiService interface -------------------------------------------


	@Override
	public void authorise() {
		super.getResponse().setAuthorised(true);
	}

	@Override
	public void load() {
		UserAccount userAccount;
		int userAccountId;

		userAccountId = super.getRequest().getPrincipal().getAccountId();
		userAccount = this.repository.findUserAccountById(userAccountId);
		// HINT: the following hack forces the realms to be loaded in memory.
		userAccount.getRealms().size(); // NOSONAR

		super.getBuffer().addData(userAccount);
	}

	@Override
	public void bind(final UserAccount userAccount) {
		String password;
		String[] properties;

		properties = UserIdentityHelper.computeProperties();
		super.bindObject(userAccount, properties);
		password = this.getRequest().getData("password", String.class);
		if (!password.equals("[MASKED-PASWORD]"))
			userAccount.setPassword(password);
	}

	@Override
	public void validate(final UserAccount userAccount) {
		String password, confirmation;
		boolean isMatching;

		password = super.getRequest().getData("password", String.class);
		confirmation = super.getRequest().getData("confirmation", String.class);
		isMatching = password.equals(confirmation);
		super.state(isMatching, "confirmation", "authenticated.user-account.form.error.confirmation-no-match");
	}

	@Override
	public void perform(final UserAccount userAccount) {
		this.repository.save(userAccount);
	}

	@Override
	public void unbind(final UserAccount userAccount) {
		Dataset dataset;
		String[] properties;

		properties = UserIdentityHelper.computeProperties("username");
		dataset = super.unbindObject(userAccount, properties);

		if (super.getRequest().getMethod().equals("GET")) {
			dataset.put("password", "[MASKED-PASWORD]");
			dataset.put("confirmation", "[MASKED-PASWORD]");
		} else {
			dataset.put("password", super.getRequest().getData("password", String.class));
			dataset.put("confirmation", super.getRequest().getData("confirmation", String.class));
		}

		super.getResponse().addData(dataset);
	}

	@Override
	public void onSuccess() {
		if (super.getRequest().getMethod().equals("POST"))
			PrincipalHelper.handleUpdate();
	}

}
