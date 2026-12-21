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
package org.eclipse.wb.internal.draw2d;

import org.eclipse.wb.internal.core.utils.ui.GridDataFactory;

import org.eclipse.draw2d.FigureCanvas;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.Layer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

/**
 *
 * @author lobas_av
 * @coverage gef.draw2d
 */
public abstract class CustomTooltipProvider implements ICustomTooltipProvider {
	protected FigureCanvas m_canvas;

	////////////////////////////////////////////////////////////////////////////
	//
	// ICustomTooltipProvider
	//
	////////////////////////////////////////////////////////////////////////////
	@Override
	public final Control createTooltipControl(Composite parent, ICustomTooltipSite site, IFigure figure) {
		m_canvas = new FigureCanvas(parent, SWT.NONE);
		GridDataFactory.create(m_canvas).fill().grab();
		m_canvas.addListener(SWT.MouseDown, site.getHideListener());
		m_canvas.addListener(SWT.MouseExit, site.getHideListener());
		//
		RootFigure rootFigure = (RootFigure) m_canvas.getContents();
		rootFigure.setForegroundColor(parent.getForeground());
		rootFigure.setBackgroundColor(parent.getBackground());
		//
		Layer layer = new Layer();
		layer.add(createTooltipFigure(figure));
		rootFigure.add(layer, "Tooltip");
		//
		return m_canvas;
	}

	@Override
	public void show(Shell shell) {
		shell.setVisible(true);
	}

	protected abstract IFigure createTooltipFigure(IFigure hostFigure);
}