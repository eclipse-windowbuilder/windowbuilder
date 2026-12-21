/*******************************************************************************
 * Copyright (c) 2026 Patrick Ziegler and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Patrick Ziegler - initial API and implementation
 *******************************************************************************/
package org.eclipse.wb.gef.core;

import org.eclipse.gef.EditPart;
import org.eclipse.gef.EditPartViewer.Conditional;

import java.util.ArrayList;
import java.util.List;

/**
 * A utility class to evaluate multiple conditionals at once. An edit-part is
 * accepted by this conditional if it is accepted by all of its contained
 * conditionals. A {@code null} conditional is always accepted.
 */
public class CompoundConditional implements Conditional {
	private final List<Conditional> conditionals = new ArrayList<>();

	/**
	 * Adds the specified conditional if not {@code null}.
	 *
	 * @param conditional The conditional to add.
	 */
	public void add(Conditional conditional) {
		conditionals.add(conditional);
	}

	@Override
	public boolean evaluate(EditPart editpart) {
		for (Conditional conditional : conditionals) {
			if (!conditional.evaluate(editpart)) {
				return false;
			}
		}
		return true;
	}
}
