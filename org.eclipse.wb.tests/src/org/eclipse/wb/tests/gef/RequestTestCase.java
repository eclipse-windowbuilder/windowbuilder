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
package org.eclipse.wb.tests.gef;

import org.eclipse.wb.gef.graphical.DesignEditPart;
import org.eclipse.wb.internal.gef.core.EditDomain;
import org.eclipse.wb.internal.gef.graphical.GraphicalViewer;

import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.Layer;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.gef.EditPart;
import org.eclipse.gef.Tool;
import org.eclipse.swt.widgets.Shell;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

/**
 * @author lobas_av
 *
 */
public abstract class RequestTestCase extends GefTestCase {
	protected Shell m_shell;
	protected EditDomain m_domain;
	protected GraphicalViewer m_viewer;
	protected EventSender m_sender;
	protected EditPart m_rootEditPart;

	////////////////////////////////////////////////////////////////////////////
	//
	// SetUp
	//
	////////////////////////////////////////////////////////////////////////////
	@Override
	@BeforeEach
	public void setUp() throws Exception {
		super.setUp();
		//
		m_shell = new Shell();
		// create domain
		m_domain = new EditDomain() {
			@Override
			public Tool getDefaultTool() {
				return null;
			}
		};
		// create viewer
		m_viewer = new GraphicalViewer();
		m_viewer.createControl(m_shell);
		m_viewer.getControl().setSize(500, 400);
		m_viewer.setEditDomain(m_domain);
		// create sender
		m_sender = new EventSender(m_viewer.getControl());
		// create root edit-part of model
		m_rootEditPart = new DesignEditPart() {
			@Override
			protected IFigure createFigure() {
				IFigure figure = new Layer();
				figure.setBounds(new Rectangle(0, 0, 500, 400));
				return figure;
			}
		};
		addChildEditPart(m_viewer.getRootEditPart(), m_rootEditPart);
	}

	@AfterEach
	public void tearDown() throws Exception {
		m_shell.dispose();
	}

	////////////////////////////////////////////////////////////////////////////
	//
	// Utils
	//
	////////////////////////////////////////////////////////////////////////////
	/**
	 * @return new {@link EditPart} added as child of given <code>parentEditPart</code>.
	 */
	protected static final RequestTestCaseEditPart addEditPart(EditPart parentEditPart,
			String name,
			RequestsLogger actualLogger,
			int x,
			int y,
			int w,
			int h) throws Exception {
		if (parentEditPart.getParent() == null) {
			throw new IllegalArgumentException("EditPart can't be added to the root");
		}
		RequestTestCaseEditPart editPart = new RequestTestCaseEditPart(name, actualLogger);
		editPart.getFigure().setBounds(new Rectangle(x, y, w, h));
		addChildEditPart(parentEditPart, editPart);
		return editPart;
	}

	/**
	 * Asserts that given {@link RequestsLogger}'s contain same sequence of events.
	 */
	protected static final void assertLoggers(RequestsLogger expectedLogger,
			RequestsLogger actualLogger) {
		actualLogger.assertEquals(expectedLogger);
		actualLogger.clear();
		expectedLogger.clear();
	}
}