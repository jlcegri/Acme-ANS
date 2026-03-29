/*
 * TesterAnalyser.java
 *
 * Copyright (C) 2024 Manuel J. Jiménez (Original author).
 * Copyright (C) 2024 Rafael Corchuelo (Refactoring).
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.testing;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;

import acme.client.helpers.CollectionHelper;
import acme.client.helpers.MathHelper;
import acme.client.helpers.StringHelper;
import acme.internals.components.swing.SwingPad;

@Component
public class TesterAnalyser {

	// Constructors -----------------------------------------------------------

	public TesterAnalyser() {
	}

	// Business methods -------------------------------------------------------

	public void run() {
		SwingPad launcher;

		TesterTrace trace;

		this.analyse("./src/test/resources/");
		this.selectedAnalysis = "complete";

		trace = this.traceMap.get(this.selectedAnalysis);
		this.components = this.buildComponents(trace);
		this.layout = this.buildLayout(this.components);
		this.fireInitialEvents();

		launcher = new SwingPad(this.components.appFrame);
		launcher.run();
	}

	// Internal state ---------------------------------------------------------


	private Map<String, TesterTrace>	traceMap;
	private String						selectedAnalysis;
	private Components					components;
	@SuppressWarnings("unused")
	private Layout						layout;

	// Inner classes ----------------------------------------------------------


	protected class Components {

		private JFrame							appFrame;

		private JComboBox<String>				analysisSelector;

		private SelectableJTable				featureTable;
		private TableRowSorter<FeatureModel>	featureSorter;
		private JTextField						featureFilter;
		private FeatureModel					featureModel;

		private SelectableJTable				requestTable;
		private TableRowSorter<TestModel>		requestSorter;
		private JTextField						requestFilter;

		private NonSelectableJTable				responseTable;
		private TableRowSorter<TestModel>		responseSorter;
		private JTextField						responseFilter;

	}

	protected class Layout {

		private JPanel		mainPanel;
		private JSplitPane	bodyPanel;
		private JPanel		featurePanel;
		private JSplitPane	testPanel;
		private JPanel		requestPanel;
		private JPanel		responsePanel;

	}

	protected class SelectableJTable extends JTable {

		// Serialisation identifier -------------------------------------------

		private static final long serialVersionUID = 1L;

		// Constructors -------------------------------------------------------


		public SelectableJTable() {
			super();
		}

		public SelectableJTable(final TableModel model) {
			super(model, null, null);

			assert model != null;
		}

		// JTable interface ---------------------------------------------------

		@Override
		protected boolean processKeyBinding(final KeyStroke keyStroke, final KeyEvent event, final int condition, final boolean pressed) {
			assert keyStroke != null;
			assert event != null;

			boolean result;
			int row;
			Rectangle rectangle;

			if (!pressed)
				row = -1;
			else if (keyStroke.getKeyCode() == KeyEvent.VK_HOME)
				row = 0;
			else if (keyStroke.getKeyCode() == KeyEvent.VK_END)
				row = this.getRowCount() - 1;
			else if (keyStroke.getKeyCode() == KeyEvent.VK_UP)
				row = Math.max(0, this.getSelectedRow() - 1);
			else if (keyStroke.getKeyCode() == KeyEvent.VK_DOWN)
				row = Math.min(this.getRowCount() - 1, this.getSelectedRow() + 1);
			else if (keyStroke.getKeyCode() == KeyEvent.VK_PAGE_UP)
				row = Math.max(0, this.getSelectedRow() - 25);
			else if (keyStroke.getKeyCode() == KeyEvent.VK_PAGE_DOWN)
				row = Math.min(this.getRowCount() - 1, this.getSelectedRow() + 25);
			else
				row = -1;

			if (row == -1)
				result = false;
			else {
				this.setRowSelectionInterval(row, row);
				rectangle = this.getCellRect(row, 0, true);
				this.scrollRectToVisible(rectangle);
				result = true;
			}

			return result;
		}
	}

	protected class NonSelectableJTable extends JTable {

		// Serialisation identifier -------------------------------------------

		private static final long serialVersionUID = 1L;

		// Constructors -------------------------------------------------------


		public NonSelectableJTable() {
			super();
		}

		public NonSelectableJTable(final TableModel model) {
			super(model);

			assert model != null;
		}

		// JTable interface ---------------------------------------------------

		@Override
		public void changeSelection(final int rowIndex, final int columnIndex, final boolean toggle, final boolean extend) {
			assert rowIndex >= 0 && rowIndex < super.getRowCount();
			assert columnIndex >= 0 && columnIndex < super.getColumnCount();

			;
		};

	}

	protected class FeatureModel extends DefaultTableModel {

		// Serialisation identifier -------------------------------------------

		private static final long serialVersionUID = 1L;

		// DefaultTableModel interface ----------------------------------------


		@Override
		public Class<?> getColumnClass(final int index) {
			assert index >= 0 && index < super.getColumnCount();

			Class<?> result;

			switch (index) {
			case 0, 1:
				result = String.class;
				break;
			case 2, 5:
				result = Integer.class;
				break;
			case 3, 4, 6, 7:
				result = Double.class;
				break;
			default:
				result = null;
				assert false;
			}

			return result;
		}

		@Override
		public boolean isCellEditable(final int row, final int column) {
			assert row >= 0 && row < super.getRowCount();
			assert column >= 0 && column < super.getColumnCount();

			return false;
		}

	}

	protected class FeatureTableRenderer extends DefaultTableCellRenderer {

		// Serialisation identifier -------------------------------------------

		private static final long			serialVersionUID	= 1L;

		// Internal state -----------------------------------------------------

		private static final DecimalFormat	formatter			= new DecimalFormat("#.00");

		// DefaultTableCellRenderer interface ---------------------------------


		@Override
		public java.awt.Component getTableCellRendererComponent(final JTable table, final Object value, final boolean isSelected, final boolean hasFocus, final int row, final int column) {
			assert table != null;
			assert value != null;
			assert row >= 0 && row < table.getRowCount();
			assert column >= 0 && column < table.getColumnCount();

			java.awt.Component result;
			String text;

			if (value instanceof Double)
				text = FeatureTableRenderer.formatter.format((double) value * 100.00);
			else if (value instanceof Integer)
				text = String.valueOf(value);
			else {
				assert value instanceof String;
				text = (String) value;
			}

			result = super.getTableCellRendererComponent(table, text, isSelected, hasFocus, row, column);

			if (isSelected) {
				result.setBackground(table.getSelectionBackground());
				result.setForeground(table.getSelectionForeground());
			} else {
				result.setBackground(Color.WHITE);
				result.setForeground(Color.BLACK);
			}

			result = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

			return result;
		}
	}

	protected class TestModel extends DefaultTableModel {

		// Serialisation identifier -------------------------------------------

		private static final long serialVersionUID = 1L;

		// Constructors -------------------------------------------------------


		public TestModel() {
			super();
		}

		public TestModel(final Object[][] data, final Object[] columnNames) {
			super(data, columnNames);

			assert data != null;
			assert columnNames != null && columnNames.length > 0;
		}

		// DefaultTableModel interface ----------------------------------------

		@Override
		public Class<?> getColumnClass(final int index) {
			assert index >= 0 && index < super.getColumnCount();

			Class<?> result;

			result = Object.class;

			return result;
		}

		@Override
		public boolean isCellEditable(final int row, final int column) {
			assert row >= 0 && row < super.getRowCount();
			assert column >= 0 && column < super.getColumnCount();

			return false;
		}
	}

	protected class TestTableRenderer extends DefaultTableCellRenderer {

		// Serialisation identifier -------------------------------------------

		private static final long	serialVersionUID	= 1L;

		// Internal state -----------------------------------------------------

		private Map<String, Color>	stripMap;
		private boolean				toggle;

		// Constructors -------------------------------------------------------


		public TestTableRenderer() {
			super();

			this.stripMap = new HashMap<String, Color>();
			this.toggle = false;
		}

		// DefaultTableCellRenderer interface ---------------------------------

		@Override
		public java.awt.Component getTableCellRendererComponent(final JTable table, final Object value, final boolean isSelected, final boolean hasFocus, final int row, final int column) {
			assert table != null;
			// HINT: value can be null.
			assert row >= 0;
			assert column >= 0;

			java.awt.Component target;
			int requestIdIndex;
			String uuid;
			Color colour;

			target = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			requestIdIndex = table.getColumnModel().getColumnIndex("request-id");
			uuid = (String) table.getValueAt(row, requestIdIndex);

			if (!this.stripMap.containsKey(uuid)) {
				this.toggle = !this.toggle;
				colour = this.toggle ? Color.decode("#edf6fc") : Color.WHITE;
				this.stripMap.put(uuid, colour);
			}

			if (isSelected)
				colour = table.getSelectionBackground();
			else
				colour = this.stripMap.get(uuid);

			target.setBackground(colour);

			return target;
		}
	}

	// UI ancillary builders --------------------------------------------------


	protected Components buildComponents(final TesterTrace trace) {
		assert trace != null;

		Components result;

		result = this.createComponents(trace);
		this.attachListeners(trace, result);
		this.attachActions(trace, result);

		return result;
	}

	protected Components createComponents(final TesterTrace trace) {
		assert trace != null;

		Components result;

		result = new Components();

		{
			Toolkit toolkit;
			Dimension screenSize;
			Dimension minimumSize;
			int x, y;

			minimumSize = new Dimension(800, 600);

			result.appFrame = new JFrame("Analyser");
			result.appFrame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
			result.appFrame.setSize(1280, 800);
			result.appFrame.setMinimumSize(minimumSize);

			toolkit = Toolkit.getDefaultToolkit();
			screenSize = toolkit.getScreenSize();
			x = (screenSize.width - result.appFrame.getWidth()) / 2;
			y = (screenSize.height - result.appFrame.getHeight()) / 2;

			result.appFrame.setLocation(x, y);
		}

		{
			String[] options;

			options = new String[] {
				"Complete", "Safe", "Hack"
			};
			result.analysisSelector = new JComboBox<String>(options);
		}

		{
			FeatureTableRenderer renderer;

			renderer = new FeatureTableRenderer();

			result.featureModel = new FeatureModel();
			result.featureSorter = new TableRowSorter<FeatureModel>(result.featureModel);

			result.featureTable = new SelectableJTable(result.featureModel);
			result.featureTable.setDefaultRenderer(Object.class, renderer);
			result.featureTable.setRowSorter(result.featureSorter);
			result.featureTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		}

		{
			// HINT: the model, the renderer, the sorter, and the listeners are added on demand.
			result.requestTable = new SelectableJTable();
			result.requestTable.setAutoCreateRowSorter(false);
			result.requestTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		}

		{
			// HINT: the model, the renderer, the sorter, and the listeners are added on demand.
			result.responseTable = new NonSelectableJTable();
			result.responseTable.setAutoCreateRowSorter(false);
			result.responseTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		}

		{
			result.featureFilter = new JTextField(15);
			result.featureFilter.setToolTipText("Search");
			result.featureFilter.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
		}

		{
			result.requestFilter = new JTextField(15);
			result.requestFilter.setToolTipText("Search");
			result.requestFilter.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
		}

		{
			result.responseFilter = new JTextField(15);
			result.responseFilter.setToolTipText("Search");
			result.responseFilter.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
		}

		return result;
	}

	protected void attachListeners(final TesterTrace analysis, final Components components) {
		assert analysis != null;
		assert components != null;

		{
			components.featureTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {

				@Override
				public void valueChanged(final ListSelectionEvent event) {
					assert event != null;

					int rowIndex;
					String verb, path, feature;
					TestTableRenderer renderer;
					TestModel requestModel, responseModel;
					Pair<List<Map<String, String>>, List<String>> requestTests, responseTests;
					String[][] requestTable, responseTable;

					rowIndex = components.featureTable.getSelectedRow();
					if (rowIndex >= 0 && !event.getValueIsAdjusting()) {
						verb = (String) components.featureTable.getValueAt(rowIndex, 0);
						path = (String) components.featureTable.getValueAt(rowIndex, 1);
						feature = String.format("%s %s", verb, path);
						renderer = new TestTableRenderer();

						requestTests = TesterAnalyser.this.findTests(feature, "REQUEST");
						requestTable = TesterAnalyser.this.createTestTableContent(requestTests.getFirst(), requestTests.getSecond());
						requestModel = new TestModel(requestTable, requestTests.getSecond().toArray());
						components.requestSorter = new TableRowSorter<TestModel>(requestModel);
						for (int i = 0; i < requestModel.getColumnCount(); i++)
							components.requestSorter.setSortable(i, false);
						components.requestTable.setModel(requestModel);
						components.requestTable.setDefaultRenderer(Object.class, renderer);
						components.requestTable.setRowSorter(components.requestSorter);
						TesterAnalyser.this.adjustColumnWidths(components.requestTable);

						responseTests = TesterAnalyser.this.findTests(feature, "RESPONSE");
						responseTable = TesterAnalyser.this.createTestTableContent(responseTests.getFirst(), responseTests.getSecond());
						responseModel = new TestModel(responseTable, responseTests.getSecond().toArray());
						components.responseSorter = new TableRowSorter<TestModel>(responseModel);
						for (int i = 0; i < responseModel.getColumnCount(); i++)
							components.responseSorter.setSortable(i, false);
						components.responseTable.setModel(responseModel);
						components.responseTable.setDefaultRenderer(Object.class, renderer);
						components.responseTable.setRowSorter(components.responseSorter);
						TesterAnalyser.this.adjustColumnWidths(components.responseTable);

						TesterAnalyser.this.attachTestListeners(components);
					}
				}
			});
		}

		{
			components.analysisSelector.addActionListener(event -> {
				assert event != null;

				String selectedOption;
				List<String> features;
				Object[][] featureDataVector;
				final String[] columnNames = {
					"Verb", "Feature", //
					"Request counter", "Request entropy", "Request Simpson", "Response counter", //
					"Response entropy", "Response Simpson"
				};

				selectedOption = (String) components.analysisSelector.getSelectedItem();
				TesterAnalyser.this.selectedAnalysis = selectedOption.toLowerCase();
				features = TesterAnalyser.this.traceMap.get(TesterAnalyser.this.selectedAnalysis).getFeatures();
				featureDataVector = TesterAnalyser.this.createFeatureDataVector(features);

				if (featureDataVector.length > 0)
					TesterAnalyser.this.components.featureModel.setDataVector(featureDataVector, columnNames);
				else
					TesterAnalyser.this.components.featureModel.setRowCount(0);

				TesterAnalyser.this.clearTests();
			});
		}

		{
			components.featureFilter.addKeyListener(new KeyAdapter() {

				@Override
				public void keyReleased(final KeyEvent event) {
					assert event != null;

					String text, pattern;
					RowFilter<Object, Object> filter;

					text = TesterAnalyser.this.components.featureFilter.getText();
					if (StringHelper.isBlank(text))
						TesterAnalyser.this.components.featureSorter.setRowFilter(null);
					else {
						pattern = String.format("(?i)%s", Pattern.quote(text));
						filter = RowFilter.regexFilter(pattern);
						TesterAnalyser.this.components.featureSorter.setRowFilter(filter);
						TesterAnalyser.this.clearTests();
					}
				}
			});

		}

	}

	protected void attachTestListeners(final Components components) {
		assert components != null;

		{
			KeyListener[] listeners;

			listeners = components.requestFilter.getKeyListeners();
			for (KeyListener listener : listeners)
				components.requestFilter.removeKeyListener(listener);

			components.requestFilter.addKeyListener(new KeyAdapter() {

				@Override
				public void keyReleased(final KeyEvent event) {
					assert event != null;

					String text, pattern;
					RowFilter<Object, Object> filter;

					text = components.requestFilter.getText().trim();
					if (StringHelper.isBlank(text))
						components.requestSorter.setRowFilter(null);
					else {
						pattern = String.format("(?i)%s", Pattern.quote(text));
						filter = RowFilter.regexFilter(pattern);
						components.requestSorter.setRowFilter(filter);
					}
				}
			});

			TesterAnalyser.this.simulateEnter(components.requestFilter);
		}

		{
			components.requestTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {

				@Override
				public void valueChanged(final ListSelectionEvent event) {
					assert event != null;

					int rowIndex;
					int requestIdIndex, responseIdIndex;
					String requestUuid, responseUuid;
					Rectangle rectangle;

					rowIndex = TesterAnalyser.this.components.requestTable.getSelectedRow();
					if (rowIndex >= 0 && !event.getValueIsAdjusting()) {
						requestIdIndex = TesterAnalyser.this.components.requestTable.getColumnModel().getColumnIndex("request-id");
						responseIdIndex = TesterAnalyser.this.components.responseTable.getColumnModel().getColumnIndex("request-id");

						requestUuid = (String) TesterAnalyser.this.components.requestTable.getValueAt(rowIndex, requestIdIndex);

						TesterAnalyser.this.components.responseTable.clearSelection();
						for (int i = 0; i < TesterAnalyser.this.components.responseTable.getRowCount(); i++) {
							responseUuid = (String) TesterAnalyser.this.components.responseTable.getValueAt(i, responseIdIndex);
							if (requestUuid.equals(responseUuid)) {
								TesterAnalyser.this.components.responseTable.addRowSelectionInterval(i, i);
								rectangle = TesterAnalyser.this.components.responseTable.getCellRect(i, 0, true);
								TesterAnalyser.this.components.responseTable.scrollRectToVisible(rectangle);
							}
						}
					}
				}
			});
		}

		{
			KeyListener[] listeners;

			listeners = this.components.responseFilter.getKeyListeners();
			for (KeyListener listener : listeners)
				this.components.responseFilter.removeKeyListener(listener);

			this.components.responseFilter.addKeyListener(new KeyAdapter() {

				@Override
				public void keyReleased(final KeyEvent event) {
					assert event != null;

					String text, pattern;
					RowFilter<Object, Object> filter;

					text = TesterAnalyser.this.components.responseFilter.getText().trim();
					if (StringHelper.isBlank(text))
						TesterAnalyser.this.components.responseSorter.setRowFilter(null);
					else {
						pattern = String.format("(?i)%s", Pattern.quote(text));
						filter = RowFilter.regexFilter(pattern);
						TesterAnalyser.this.components.responseSorter.setRowFilter(filter);
					}
				}
			});

			TesterAnalyser.this.simulateEnter(components.responseFilter);
		}
	}

	protected void attachActions(final TesterTrace trace, final Components components) {
		assert trace != null;
		assert components != null;

	}

	protected Layout buildLayout(final Components components) {
		assert components != null;

		Layout result;

		result = new Layout();

		{
			JScrollPane featureScroller;
			JPanel searchBar;

			this.adjustColumnWidths(components.featureTable);

			featureScroller = new JScrollPane(components.featureTable);
			result.featurePanel = new JPanel(new GridBagLayout());
			result.featurePanel.add(featureScroller, this.createConstraints(1.00, 0.98, 0, 0));

			searchBar = new JPanel(new GridBagLayout());
			searchBar.add(new JLabel("Search"), this.createConstraints(0.10, 1.00, 0, 1));
			searchBar.add(components.featureFilter, this.createConstraints(0.90, 1.00, 1, 1));
			result.featurePanel.add(searchBar, this.createConstraints(1, 0.02, 0, 1));
			result.featurePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Features", TitledBorder.CENTER, TitledBorder.TOP));
		}

		{
			JScrollPane requestScroller;
			JPanel searchBar;

			result.requestPanel = new JPanel(new GridBagLayout());

			components.requestTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
			requestScroller = new JScrollPane(components.requestTable);
			result.requestPanel.add(requestScroller, this.createConstraints(0.50, 0.98, 0, 2));

			searchBar = new JPanel(new GridBagLayout());
			searchBar.add(new JLabel("Search"), this.createConstraints(0.10, 0.02, 0, 3));
			searchBar.add(components.requestFilter, this.createConstraints(0.90, 0.02, 1, 3));
			result.requestPanel.add(searchBar, this.createConstraints(0.50, 0.02, 0, 3));
			result.requestPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Requests", TitledBorder.CENTER, TitledBorder.TOP));
		}

		{
			JScrollPane responseScroller;
			JPanel searchBar;

			components.responseTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

			responseScroller = new JScrollPane(components.responseTable);
			result.responsePanel = new JPanel(new GridBagLayout());
			result.responsePanel.add(responseScroller, this.createConstraints(0.50, 1.00, 1, 2));

			searchBar = new JPanel(new GridBagLayout());
			searchBar.add(new JLabel("Search"), this.createConstraints(0.10, 0.02, 0, 3));
			searchBar.add(components.responseFilter, this.createConstraints(0.90, 0.02, 1, 3));
			result.responsePanel.add(searchBar, this.createConstraints(0.50, 0.02, 1, 3));
			result.responsePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Responses", TitledBorder.CENTER, TitledBorder.TOP));
		}

		{
			result.testPanel = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, result.requestPanel, result.responsePanel);
			result.testPanel.setResizeWeight(0.50);
		}

		{
			result.bodyPanel = new JSplitPane(JSplitPane.VERTICAL_SPLIT, result.featurePanel, result.testPanel);
			result.bodyPanel.setResizeWeight(0.50);
		}

		{
			result.mainPanel = new JPanel(new GridBagLayout());
			result.mainPanel.add(components.analysisSelector, this.createConstraints(1, 0.01, 0, 0));
			result.mainPanel.add(result.bodyPanel, this.createConstraints(1, 0.99, 0, 1));
		}

		components.appFrame.getContentPane().add(result.mainPanel);

		return result;
	}

	protected void fireInitialEvents() {
		{
			JComboBox<String> combo;

			combo = this.components.analysisSelector;
			combo.setSelectedIndex(0);
		}
	}

	// Ancillary methods ------------------------------------------------------

	protected void analyse(final String root) {
		assert !StringHelper.isBlank(root);

		TraceParser safeAnalyser, hackAnalyser, completeAnalyser;

		this.traceMap = new HashMap<String, TesterTrace>();

		safeAnalyser = new TraceParser();
		safeAnalyser.analyse(root, "safe");
		this.traceMap.put("safe", safeAnalyser.getAnalysis());

		hackAnalyser = new TraceParser();
		hackAnalyser.analyse(root, "hack");
		this.traceMap.put("hack", hackAnalyser.getAnalysis());

		completeAnalyser = new TraceParser();
		completeAnalyser.analyse(root, "safe");
		completeAnalyser.analyse(root, "hack");
		this.traceMap.put("complete", completeAnalyser.getAnalysis());
	}

	protected void clearTests() {
		TestModel requestModel, responseModel;

		requestModel = new TestModel();
		TesterAnalyser.this.components.requestTable.setModel(requestModel);

		responseModel = new TestModel();
		TesterAnalyser.this.components.responseTable.setModel(responseModel);
	}

	protected void adjustColumnWidths(final JTable table) {
		assert table != null;

		for (int columnIndex = 0; columnIndex < table.getColumnCount(); columnIndex++) {
			int maxWidth;
			boolean likelyJson;
			Object value;
			TableColumn column;
			TableCellRenderer renderer;
			java.awt.Component component;

			column = table.getColumnModel().getColumn(columnIndex);
			// renderer = column.getHeaderRenderer();
			renderer = table.getTableHeader().getDefaultRenderer();
			component = renderer.getTableCellRendererComponent(table, column.getHeaderValue(), false, false, -1, columnIndex);
			maxWidth = component.getPreferredSize().width;
			column.setPreferredWidth(maxWidth);
			likelyJson = false;
			if (!StringHelper.anyOf((String) column.getHeaderValue(), "payload|request-id"))
				for (int rowIndex = 0; rowIndex < table.getRowCount(); rowIndex++) {
					renderer = table.getCellRenderer(rowIndex, columnIndex);
					value = table.getValueAt(rowIndex, columnIndex);
					component = renderer.getTableCellRendererComponent(table, value, false, false, rowIndex, columnIndex);
					maxWidth = Math.max(maxWidth, component.getPreferredSize().width);
					likelyJson = likelyJson || value instanceof String && StringHelper.startsWith((String) value, "[{", false);
				}
			if (!likelyJson) {
				maxWidth = Math.min(maxWidth + 5, 256);
				column.setPreferredWidth(maxWidth);
			}
		}
	}

	protected GridBagConstraints createConstraints(final double wx, final double wy, final int gx, final int gy) {
		assert wx >= 0.00 && wx <= 1.00;
		assert wy >= 0.00 && wy <= 1.00;
		assert gx >= 0.00;
		assert gy >= 0.00;

		GridBagConstraints result;

		result = new GridBagConstraints();

		result.fill = GridBagConstraints.BOTH;
		result.weightx = wx;
		result.weighty = wy;
		result.gridx = gx;
		result.gridy = gy;

		return result;
	}

	protected Pair<List<Map<String, String>>, List<String>> findTests(final String feature, final String type) {
		assert !StringHelper.isBlank(feature);
		assert !StringHelper.isBlank(type);

		Pair<List<Map<String, String>>, List<String>> result;
		List<String> parameters;
		List<Map<String, String>> featureTests;
		List<String> requestFeatures;

		parameters = new ArrayList<String>();
		featureTests = new ArrayList<Map<String, String>>();
		requestFeatures = this.traceMap.get(this.selectedAnalysis).getFeatures().stream().filter(feat -> feat.contains(feature) && feat.contains(type)).toList();

		if (!requestFeatures.isEmpty()) {
			featureTests = this.traceMap.get(this.selectedAnalysis).getTests(requestFeatures.get(0));
			parameters = this.traceMap.get(this.selectedAnalysis).getParameters(requestFeatures.get(0));
		}

		result = Pair.of(featureTests, parameters);

		return result;
	}

	protected Object[][] createFeatureDataVector(final List<String> features) {
		assert !StringHelper.someBlank(features);

		Object[][] result;
		List<String> cleanFeatures;
		int numRows;

		cleanFeatures = features.stream().map(feat -> feat.replaceAll("( - REQUEST| - RESPONSE)", "").trim()).toList();
		cleanFeatures = new HashSet<String>(cleanFeatures).stream().sorted().toList();
		numRows = cleanFeatures.size();
		result = new Object[numRows][4];

		for (int i = 0; i < cleanFeatures.size(); i++) {
			String rawFeature;

			rawFeature = cleanFeatures.get(i);
			result[i] = this.getFeatureDataVector(rawFeature);
		}

		return result;
	}

	protected double computeAverageIndicator(final List<Map<String, String>> data, final String indicator) {
		assert !CollectionHelper.someNull(data);
		assert StringHelper.anyOf(indicator, "entropy|simpson");

		double result;
		Map<String, List<String>> columnMap;

		columnMap = new HashMap<String, List<String>>();
		for (Map<String, String> row : data)
			for (Map.Entry<String, String> entry : row.entrySet()) {
				String key, value;
				List<String> values;

				key = entry.getKey();
				value = entry.getValue();

				if (!StringHelper.anyOf(key, "id|version|request-id|payload") && !StringHelper.startsWith(value, "[{", true)) {
					values = columnMap.computeIfAbsent(key, k -> new ArrayList<String>());
					values.add(value);
				}
			}

		if (columnMap.isEmpty())
			result = 0.00;
		else {
			result = 0.00;
			for (List<String> values : columnMap.values())
				if (indicator.equals("entropy"))
					result += MathHelper.computeEntropy(values);
				else
					result += 1.00 - MathHelper.computeSimpson(values);
			result /= columnMap.size();
		}

		return result;
	}

	protected Object[] getFeatureDataVector(final String feature) {
		assert !StringHelper.isBlank(feature);

		Object[] result;
		String[] parts;
		String verb, path;
		List<Map<String, String>> requestTests, responseTests;
		Pair<Double, Double> requestLevels, responseLevels;

		parts = feature.split(" ");
		assert parts.length == 2;
		verb = parts[0];
		path = parts[1];
		requestTests = this.findTests(feature, "REQUEST").getFirst();
		requestLevels = this.computeIndicators(requestTests);
		responseTests = this.findTests(feature, "RESPONSE").getFirst();
		responseLevels = this.computeIndicators(responseTests);

		result = new Object[8];
		result[0] = verb;
		result[1] = path;
		result[2] = requestTests.size();
		result[3] = requestLevels.getFirst();
		result[4] = requestLevels.getSecond();
		result[5] = responseTests.size();
		result[6] = responseLevels.getFirst();
		result[7] = responseLevels.getSecond();

		return result;
	}

	protected Pair<Double, Double> computeIndicators(final List<Map<String, String>> tests) {
		assert tests != null;

		Pair<Double, Double> result;
		Set<String> keys;
		int columnCounter;
		double responseRatio;
		double averageEntropy, entropyLevel;
		double averageSimpson, simpsonLevel;

		entropyLevel = 0.00;
		simpsonLevel = 0.00;
		if (!tests.isEmpty()) {
			keys = tests.get(0).keySet();
			columnCounter = keys.size();
			columnCounter -= keys.contains("id") ? 1 : 0;
			columnCounter -= keys.contains("version") ? 1 : 0;
			columnCounter -= keys.contains("request-id") ? 1 : 0;
			columnCounter -= keys.contains("http-status") ? 1 : 0;
			assert columnCounter >= 0;
			if (columnCounter > 0) {
				responseRatio = Math.min(1.00, (double) tests.size() / (double) columnCounter);
				averageEntropy = this.computeAverageIndicator(tests, "entropy");
				entropyLevel = Math.min(1.00, responseRatio * averageEntropy);
				averageSimpson = this.computeAverageIndicator(tests, "simpson");
				simpsonLevel = Math.min(1.00, responseRatio * averageSimpson);
			}
		}

		result = Pair.of(entropyLevel, simpsonLevel);

		return result;
	}

	protected String[][] createTestTableContent(final List<Map<String, String>> tests, final List<String> parameters) {
		assert !CollectionHelper.someNull(tests);
		assert parameters != null;

		String[][] result;
		int numberRows, numberParameters;

		numberRows = tests.size();
		numberParameters = parameters.size();
		result = new String[numberRows][numberParameters];
		for (int i = 0; i < numberRows; i++) {
			Map<String, String> rawFeature;

			rawFeature = tests.get(i);
			for (int j = 0; j < parameters.size(); j++)
				result[i][j] = rawFeature.get(parameters.get(j));
		}

		return result;
	}

	private void simulateEnter(final JTextField field) {
		assert field != null;

		KeyEvent event;

		event = new KeyEvent(field, KeyEvent.KEY_RELEASED, System.currentTimeMillis(), 0, KeyEvent.VK_ENTER, '\n');
		// Toolkit.getDefaultToolkit().getSystemEventQueue().postEvent(enterPress);
		field.dispatchEvent(event);
	}

}
