/*
 * DatatableOutput.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.client.components.datatables;

import java.util.List;

import acme.client.components.basis.AbstractObject;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DatatableOutput<T> extends AbstractObject {

	// Serialisation version -------------------------------------------------- 

	private static final long	serialVersionUID	= 1L;

	// Properties -------------------------------------------------------------

	private int					draw;

	private List<T>				data;

	private long				recordsFiltered;

	private long				recordsTotal;

	// Constructors -----------------------------------------------------------


	public DatatableOutput(final int draw, final List<T> data, final long recordsFiltered, final long recordsTotal) {
		assert data != null;
		assert recordsFiltered >= 0 && recordsFiltered <= recordsTotal;
		assert recordsTotal >= 0;

		this.draw = draw;
		this.data = data;
		this.recordsFiltered = recordsFiltered;
		this.recordsTotal = recordsTotal;
	}
}
