/*
 * DefaultUserIdentity.java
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

import java.beans.Transient;

import acme.client.components.basis.AbstractDatatype;
import acme.client.components.mappings.Automapped;
import acme.client.components.validation.Mandatory;
import acme.client.components.validation.ValidEmail;
import acme.client.components.validation.ValidString;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class DefaultUserIdentity extends AbstractDatatype {

	// HINT: this datatype is not @Embeddable since this would prevent user 
	// HINT+ identities from being extended in user projects.  Neither can it be 
	// HINT+ abstract because it needs to be serialised and deserialised.

	// Serialisation version --------------------------------------------------

	private static final long	serialVersionUID	= 1L;

	// Attributes -------------------------------------------------------------

	@Mandatory
	@ValidString(min = 1, max = 75)
	@Automapped
	private String				name;

	@Mandatory
	@ValidString(min = 1, max = 75)
	@Automapped
	private String				surname;

	@Mandatory
	@ValidEmail
	@Automapped
	private String				email;

	// Derived attributes -----------------------------------------------------


	@Transient
	public String getFullName() {
		StringBuilder result;

		result = new StringBuilder();
		result.append(this.surname);
		result.append(", ");
		result.append(this.name);

		return result.toString();
	}

}
