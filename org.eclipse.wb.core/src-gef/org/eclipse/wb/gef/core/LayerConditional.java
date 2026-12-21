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

import org.eclipse.draw2d.FigureUtilities;
import org.eclipse.draw2d.Layer;
import org.eclipse.gef.EditPart;
import org.eclipse.gef.EditPartViewer.Conditional;
import org.eclipse.gef.GraphicalEditPart;

import java.util.Objects;

/**
 * Conditional that only accepts edit-parts whose figure is a descendant of the
 * specified {@link Layer}.
 */
public class LayerConditional implements Conditional {
	private final Layer layer;

	/**
	 * Creates a new conditional that accepts all graphical edit-parts whose figure
	 * is a descendant of the given given layer.
	 *
	 * @param layer The layer. Must not be {@code null}.
	 */
	public LayerConditional(Layer layer) {
		this.layer = Objects.requireNonNull(layer, "Layer must not be null");
	}

	@Override
	public boolean evaluate(EditPart editPart) {
		if (editPart instanceof GraphicalEditPart graphicalEditPart) {
			return FigureUtilities.isAncestor(layer, graphicalEditPart.getFigure());
		}
		return false;
	}
}
