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

import org.eclipse.wb.core.branding.BrandingUtils;
import org.eclipse.wb.gef.core.IEditPartViewer;

import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.Layer;
import org.eclipse.draw2d.LayeredPane;
import org.eclipse.draw2d.StackLayout;
import org.eclipse.draw2d.Viewport;
import org.eclipse.draw2d.geometry.Dimension;
import org.eclipse.gef.DragTracker;
import org.eclipse.gef.EditPart;
import org.eclipse.gef.LayerConstants;
import org.eclipse.gef.Request;
import org.eclipse.gef.editparts.LayerManager;
import org.eclipse.gef.editparts.SimpleRootEditPart;
import org.eclipse.gef.tools.MarqueeDragTracker;

/**
 * A {@link RootEditPart} is the <i>root</i> of an {@link IEditPartViewer}. It bridges the gap
 * between the {@link IEditPartViewer} and its contents. It does not correspond to anything in the
 * model, and typically can not be interacted with by the User. The Root provides a homogeneous
 * context for the applications "real" EditParts.
 *
 * @author lobas_av
 * @coverage gef.graphical
 */
public class RootEditPart extends SimpleRootEditPart implements LayerManager {

	/**
	 * Custom layer that doesn't contribute to the size of its parent layout.
	 */
	private static class DesignLayer extends Layer {
		@Override
		public Dimension getPreferredSize(int wHint, int hHint) {
			return new Dimension();
		}
	}

	private final boolean m_branding;
	private LayeredPane m_innerLayers;

	public RootEditPart(boolean branding) {
		m_branding = branding;
	}

	////////////////////////////////////////////////////////////////////////////
	//
	// Layer's
	//
	////////////////////////////////////////////////////////////////////////////

	/**
	 * Creates the top-most set of layers on the given layered pane
	 *
	 * @param layeredPane the parent for the created layers
	 */
	protected void createLayers(LayeredPane layeredPane) {
		Layer primaryLayer = new Layer();
		primaryLayer.setLayoutManager(new StackLayout());
		layeredPane.add(new DesignLayer(), IEditPartViewer.PRIMARY_LAYER_SUB_1);
		layeredPane.add(primaryLayer, LayerConstants.PRIMARY_LAYER);
		layeredPane.add(new DesignLayer(), IEditPartViewer.HANDLE_LAYER_SUB_1);
		layeredPane.add(new DesignLayer(), IEditPartViewer.HANDLE_LAYER_SUB_2);
		layeredPane.add(new DesignLayer(), LayerConstants.HANDLE_LAYER);
		layeredPane.add(new DesignLayer(), IEditPartViewer.HANDLE_LAYER_STATIC);
		layeredPane.add(new DesignLayer(), IEditPartViewer.FEEDBACK_LAYER_SUB_1);
		layeredPane.add(new DesignLayer(), IEditPartViewer.FEEDBACK_LAYER_SUB_2);
		layeredPane.add(new DesignLayer(), LayerConstants.FEEDBACK_LAYER);
		layeredPane.add(new DesignLayer(), IEditPartViewer.FEEDBACK_LAYER_ABV_1);
		layeredPane.add(new DesignLayer(), IEditPartViewer.CLICKABLE_LAYER);
		layeredPane.add(new DesignLayer(), IEditPartViewer.MENU_PRIMARY_LAYER);
		layeredPane.add(new DesignLayer(), IEditPartViewer.MENU_HANDLE_LAYER);
		layeredPane.add(new DesignLayer(), IEditPartViewer.MENU_HANDLE_LAYER_STATIC);
		layeredPane.add(new DesignLayer(), IEditPartViewer.MENU_FEEDBACK_LAYER);
		layeredPane.add(new DesignLayer(), IEditPartViewer.TOP_LAYER);
		// TODO Can be removed once the headers use the RulerViewer and this edit-part
		// is used exclusively for the designer viewer.
		if (m_branding) {
			// add product layer
			layeredPane.add(new DesignLayer() {
				@Override
				protected void paintClientArea(Graphics graphics) {
					BrandingUtils.getBranding().paintBrandingOnCanvas(getClientArea(), graphics);
				}
			}, "product");
		}
	}

	////////////////////////////////////////////////////////////////////////////
	//
	// EditPart
	//
	////////////////////////////////////////////////////////////////////////////

	/**
	 * Return root {@link IFigure} for all {@link EditPart} {@link IFigure}'s.
	 */
	@Override
	public IFigure getContentPane() {
		return getLayer(LayerConstants.PRIMARY_LAYER);
	}

	@Override
	protected IFigure createFigure() {
		Viewport viewport = new Viewport(true);

		m_innerLayers = new LayeredPane();
		createLayers(m_innerLayers);

		viewport.setContents(m_innerLayers);
		return viewport;
	}

	@Override
	public Object getModel() {
		return LayerManager.ID;
	}

	////////////////////////////////////////////////////////////////////////////
	//
	// DragTracking
	//
	////////////////////////////////////////////////////////////////////////////
	@Override
	public DragTracker getDragTracker(Request request) {
		return new MarqueeDragTracker();
	}

	@Override
	public IFigure getLayer(Object key) {
		return m_innerLayers.getLayer(key);
	}
}