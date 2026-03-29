/*
 * DatatablesHelper.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.client.helpers;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import acme.client.components.datatables.DatatableInput;
import acme.client.components.datatables.Direction;

public class DatatablesHelper {

	// Constructors -----------------------------------------------------------

	protected DatatablesHelper() {
	}

	// Business methods --------------------------------------------------------

	public static String toSearchTerm(final DatatableInput request) {
		assert request != null;

		String result;

		result = request.getSearch().getValue();

		return result;
	}

	public static PageRequest toPageRequest(final DatatableInput request) {
		assert request != null;

		PageRequest result;
		int page, size;
		Sort sort;

		page = request.getStart();
		size = request.getLength();

		if (page > 0)
			page = page / size;
		sort = DatatablesHelper.toSort(request);

		result = PageRequest.of(page, size, sort);

		return result;
	}

	public static Sort toSort(final DatatableInput request) {
		assert request != null;
		assert !request.getOrder().isEmpty();
		assert !request.getColumns().isEmpty();
		assert !request.getOrder().isEmpty();

		Sort result;
		int columnIndex;
		String columnName;
		Direction direction;

		columnIndex = request.getOrder().get(0).getColumn();
		assert columnIndex >= 0 && columnIndex < request.getColumns().size();
		columnName = request.getColumns().get(columnIndex).getData();
		direction = request.getOrder().get(0).getDir();

		if (direction == Direction.asc)
			result = Sort.by(columnName).ascending();
		else
			result = Sort.by(columnName).descending();

		return result;
	}
}
