/*******************************************************************************
 * Copyright (c) 2011, 2026 Google, Inc. and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Google, Inc. - initial API and implementation
 *******************************************************************************/
package org.eclipse.wb.internal.gef.graphical;

import org.eclipse.wb.gef.core.CompoundConditional;
import org.eclipse.wb.gef.core.IEditPartViewer;
import org.eclipse.wb.gef.core.LayerConditional;
import org.eclipse.wb.internal.core.gef.DesignKeyHandler;

import org.eclipse.draw2d.FigureCanvas;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.Layer;
import org.eclipse.draw2d.LayeredPane;
import org.eclipse.draw2d.TreeSearch;
import org.eclipse.draw2d.geometry.Point;
import org.eclipse.gef.EditDomain;
import org.eclipse.gef.EditPart;
import org.eclipse.gef.Handle;
import org.eclipse.gef.LayerConstants;
import org.eclipse.gef.RootEditPart;
import org.eclipse.gef.ui.parts.ScrollingGraphicalViewer;
import org.eclipse.swt.graphics.Cursor;

import java.util.Collection;

/**
 * @author lobas_av
 * @coverage gef.graphical
 */
public class GraphicalViewer extends ScrollingGraphicalViewer implements IEditPartViewer {
	private EditEventManager m_eventManager;

	////////////////////////////////////////////////////////////////////////////
	//
	// Constructors
	//
	////////////////////////////////////////////////////////////////////////////
	public GraphicalViewer() {
		setKeyHandler(new DesignKeyHandler(this));
	}

	////////////////////////////////////////////////////////////////////////////
	//
	// Access
	//
	////////////////////////////////////////////////////////////////////////////
	/**
	 * Returns the SWT <code>Control</code> for this viewer.
	 */
	@Override
	public FigureCanvas getControl() {
		return (FigureCanvas) super.getControl();
	}

	/**
	 * Sets the <code>{@link EditDomain}</code> for this viewer. The Viewer will route all mouse and
	 * keyboard events to the {@link EditDomain}.
	 */
	@Override
	public void setEditDomain(EditDomain domain) {
		super.setEditDomain(domain);
		m_eventManager = new EditEventManager(getControl(), domain, this);
		getControl().getLightweightSystem().setEventDispatcher(m_eventManager);
	}

	@Override
	public org.eclipse.wb.internal.gef.core.EditDomain getEditDomain() {
		return (org.eclipse.wb.internal.gef.core.EditDomain) super.getEditDomain();
	}

	/**
	 * Set the Cursor.
	 */
	@Override
	public void setCursor(Cursor cursor) {
		m_eventManager.setOverrideCursor(cursor);
	}

	/**
	 * Creates the default root editpart. Called during construction.
	 */
	@Override
	protected void createDefaultRoot() {
		setRootEditPart(new org.eclipse.wb.internal.gef.graphical.RootEditPart(hasBranding()));
	}

	/**
	 * Indicates whether this viewer is branded.
	 */
	protected boolean hasBranding() {
		return true;
	}

	/**
	 * Set input model for this viewer.
	 */
	public void setInput(Object model) {
		RootEditPart rootEditPart = getRootEditPart();
		EditPart contentEditPart = getEditPartFactory().createEditPart(rootEditPart, model);
		rootEditPart.setContents(contentEditPart);
	}

	////////////////////////////////////////////////////////////////////////////
	//
	// Finding
	//
	////////////////////////////////////////////////////////////////////////////
	/**
	 * Returns <code>null</code> or the <code>{@link EditPart}</code> at the specified location on
	 * primary layers, using the given exclusion set and conditional.
	 */
	@Override
	public EditPart findObjectAtExcluding(Point location,
			// TODO Draw2D - Typify once lower bound is 3.22
			@SuppressWarnings("rawtypes") final Collection exclude,
			final Conditional conditional) {
		EditPart editPart = findObjectAtExcluding(location, exclude, conditional, MENU_PRIMARY_LAYER);
		if (editPart == null) {
			editPart = findObjectAtExcluding(location, exclude, conditional, LayerConstants.PRIMARY_LAYER);
		}
		return editPart;
	}

	/**
	 * Returns <code>null</code> or the <code>{@link EditPart}</code> at the specified location on
	 * specified given layer, using the given exclusion set and conditional.
	 */
	private EditPart findObjectAtExcluding(Point location,
			final Collection<IFigure> exclude,
			final Conditional conditional,
			String layerName) {
		EditPart editPart = super.findObjectAtExcluding(location, exclude, getCompoundConditional(conditional, layerName));
		if (editPart == getContents()) {
			return null;
		}
		return editPart;
	}

	/**
	 * Adapts the given conditional to only accept edit-parts whose figure is a
	 * descendant of the layer with the specified name.
	 *
	 * @param conditional The original conditional. May be {@code null}.
	 * @param layerName   The name of the layer for filtering the edit-parts.
	 * @return The compound conditional.
	 */
	private Conditional getCompoundConditional(Conditional conditional, String layerName) {
		Layer layer = (Layer) getLayerManager().getLayer(layerName);
		CompoundConditional compoundConditional = new CompoundConditional();
		compoundConditional.add(new LayerConditional(layer));
		compoundConditional.add(conditional);
		return compoundConditional;
	}

	/**
	 * Returns the <code>{@link Handle}</code> at the specified location <code>(x, y)</code>. Returns
	 * <code>null</code> if no handle exists at the given location <code>(x, y)</code>.
	 */
	@Override
	public Handle findHandleAt(Point p) {
		Handle target;
		if ((target = findTargetHandle(MENU_HANDLE_LAYER_STATIC, p)) != null) {
			return target;
		}
		if ((target = findTargetHandle(MENU_HANDLE_LAYER, p)) != null) {
			return target;
		}
		if ((target = findTargetHandle(HANDLE_LAYER_STATIC, p)) != null) {
			return target;
		}
		if ((target = findTargetHandle(LayerConstants.HANDLE_LAYER, p)) != null) {
			return target;
		}
		return null;
	}

	/**
	 * Returns the <code>{@link Handle}</code> at the specified location <code>(x, y)</code> and
	 * location in given <code>layer</code>. Returns <code>null</code> if no handle exists at the
	 * given location <code>(x, y)</code>.
	 */
	private Handle findTargetHandle(String layerName, Point p) {
		IFigure layerFigure = ((org.eclipse.wb.internal.gef.graphical.RootEditPart) getRootEditPart()).getLayer(layerName);
		return (Handle) getControl().getLightweightSystem().getRootFigure().findFigureAt(p.x, p.y,
				new TreeSearch() {
			@Override
			public boolean accept(IFigure figure) {
				return figure instanceof Handle;
			}

			@Override
			public boolean prune(IFigure figure) {
				return figure instanceof Layer && !(figure instanceof LayeredPane) && !figure.equals(layerFigure);
			}
		});
	}
}