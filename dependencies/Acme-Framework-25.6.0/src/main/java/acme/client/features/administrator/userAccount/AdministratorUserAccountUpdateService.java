/*
 * AdministratorUserAccountUpdateService.java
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

import org.springframework.beans.factory.annotation.Autowired;

import acme.client.components.models.Dataset;
import acme.client.components.principals.Administrator;
import acme.client.components.principals.Anonymous;
import acme.client.components.principals.UserAccount;
import acme.client.helpers.StringHelper;
import acme.client.services.AbstractGuiService;
import acme.client.services.GuiService;

@GuiService
public class AdministratorUserAccountUpdateService extends AbstractGuiService<Administrator, UserAccount> {

	// Internal state ---------------------------------------------------------

	@Autowired
	private AdministratorUserAccountRepository repository;

	// AbstractGuiService interface -------------------------------------------


	@Override
	public void authorise() {
		boolean status;
		UserAccount userAccount;
		int id;

		id = this.getRequest().getData("id", int.class);
		userAccount = this.repository.findUserAccountById(id);
		status = !userAccount.hasRealmOfType(Administrator.class) && !userAccount.hasRealmOfType(Anonymous.class);

		super.getResponse().setAuthorised(status);
	}

	@Override
	public void load() {
		UserAccount userAccount;
		int id;

		id = this.getRequest().getData("id", int.class);
		userAccount = this.repository.findUserAccountById(id);

		super.getBuffer().addData(userAccount);
	}

	@Override
	public void bind(final UserAccount userAccount) {
		boolean status;

		status = super.getRequest().getData("status", boolean.class);
		userAccount.setEnabled(status);
	}

	@Override
	public void validate(final UserAccount userAccount) {
		;
	}

	@Override
	public void perform(final UserAccount userAccount) {
		this.repository.save(userAccount);
	}

	@Override
	public void unbind(final UserAccount userAccount) {
		Dataset dataset;

		dataset = super.unbindObject(userAccount, "username", "identity.name", "identity.surname", "identity.email");
		dataset.put("roleList", StringHelper.toClazzString(userAccount.getRealms()));
		dataset.put("status", userAccount.isEnabled());
		dataset.put("canUpdate", !userAccount.hasRealmOfType(Administrator.class) && !userAccount.hasRealmOfType(Anonymous.class));

		super.getResponse().addData(dataset);
	}

}
