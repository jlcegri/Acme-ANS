/*
 * AdministratorUserAccountListService.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.client.features.administrator.userAccount;

import java.util.Collection;

import org.springframework.beans.factory.annotation.Autowired;

import acme.client.components.models.Dataset;
import acme.client.components.principals.Administrator;
import acme.client.components.principals.UserAccount;
import acme.client.helpers.StringHelper;
import acme.client.services.AbstractGuiService;
import acme.client.services.GuiService;

@GuiService
public class AdministratorUserAccountListService extends AbstractGuiService<Administrator, UserAccount> {

	// Internal state ---------------------------------------------------------

	@Autowired
	private AdministratorUserAccountRepository repository;

	// AbstractGuiService interface -------------------------------------------


	@Override
	public void authorise() {
		super.getResponse().setAuthorised(true);
	}

	@Override
	public void load() {
		Collection<UserAccount> userAccounts;

		userAccounts = this.repository.findAllUserAccounts();
		super.getBuffer().addData(userAccounts);
	}

	@Override
	public void unbind(final UserAccount userAccount) {
		assert userAccount != null;

		Dataset dataset;

		dataset = super.unbindObject(userAccount, "username", "identity.name", "identity.surname", "identity.email");
		dataset.put("roleList", StringHelper.toClazzString(userAccount.getRealms()));
		dataset.put("status", userAccount.isEnabled());

		super.getResponse().addData(dataset);
	}

}
