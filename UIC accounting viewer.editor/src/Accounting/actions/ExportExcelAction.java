package Accounting.actions;

import java.io.FileOutputStream;

import org.apache.poi.ss.usermodel.Workbook;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.preferences.IEclipsePreferences;
import org.eclipse.core.runtime.preferences.InstanceScope;
import org.eclipse.emf.edit.domain.IEditingDomainProvider;
import org.eclipse.jface.dialogs.ProgressMonitorDialog;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Shell;
import org.osgi.service.prefs.BackingStoreException;

import Accounting.AccountingViewerData;
import Accounting.presentation.AccountingEditor;
import Accounting.presentation.AccountingEditorPlugin;
import Accounting.utils.AccountingUtils;


public class ExportExcelAction extends BasicAction {
	
	
	protected IEditingDomainProvider editingDomainProvider = null;
	
	public ExportExcelAction(IEditingDomainProvider editingDomainProvider) {
		super("Export to Excel", editingDomainProvider);
		this.editingDomainProvider = editingDomainProvider;
		this.setToolTipText(this.getText());
		setImageDescriptor(AccountingUtils.getImageDescriptor("/icons/Crystal_Clear_mimetype_vcalendar.png")); //$NON-NLS-1$
	}
	
	public ExportExcelAction(String text, IEditingDomainProvider editingDomainProvider) {
		super(text, editingDomainProvider);
		this.setToolTipText(this.getText());
		setImageDescriptor(AccountingUtils.getImageDescriptor("/icons/48px-Crystal_Clear_mimetype_vcalendar.png")); //$NON-NLS-1$
		this.editingDomainProvider = editingDomainProvider;
	}

	
	protected void run (IStructuredSelection structuredSelection) {
		
		final AccountingViewerData accounting = AccountingUtils.getAccounting();
		
		final AccountingEditor editor = AccountingUtils.getActiveEditor();
		
		
		if (accounting == null ||
				accounting.getAccountingFile() == null ||
				accounting.getAccountingFile().getAccountingRecords() == null ||
				accounting.getAccountingFile().getAccountingRecords().getAccountingRecords() == null ||
				accounting.getAccountingFile().getAccountingRecords().getAccountingRecords().isEmpty() ) {
				MessageBox dialog =  new MessageBox(Display.getDefault().getActiveShell(), SWT.ICON_ERROR | SWT.OK);
				dialog.setText("No data available for export");
				dialog.setMessage(dialog.getText());
				dialog.open(); 
				return;
		}
			
		if (accounting.getAccountingFile() == null || 
				accounting.getAccountingFile().getAccountingDelivery() == null ) {
				MessageBox dialog =  new MessageBox(Display.getDefault().getActiveShell(), SWT.ICON_ERROR | SWT.OK);
				dialog.setText("Delivery Data are missing");
				dialog.setMessage(dialog.getText());
				dialog.open(); 
				return;
		}
			
		if (accounting.getAccountingFile() == null || 
				accounting.getAccountingFile().getAccountingDelivery().getCreationDate() == null ) {
				MessageBox dialog =  new MessageBox(Display.getDefault().getActiveShell(), SWT.ICON_ERROR | SWT.OK);
				dialog.setText("Creation Date in Delivery Data is missing");
				dialog.setMessage(dialog.getText());
				dialog.open(); 
				return;
			}

		if (accounting.getAccountingFile() == null || 
					accounting.getAccountingFile().getAccountingDelivery().getInvoiceRecipient() == null ) {
					MessageBox dialog =  new MessageBox(Display.getDefault().getActiveShell(), SWT.ICON_ERROR | SWT.OK);
					dialog.setText("Invoice Recipient in Delivery Data is missing");
					dialog.setMessage(dialog.getText());
					dialog.open(); 
					return;
		}
			
		if (accounting.getAccountingFile() == null || 
					accounting.getAccountingFile().getAccountingDelivery().getInvoicingParty() == null ) {
					MessageBox dialog =  new MessageBox(Display.getDefault().getActiveShell(), SWT.ICON_ERROR | SWT.OK);
					dialog.setText("Invoicing Party in Delivery Data is missing");
					dialog.setMessage(dialog.getText());
					dialog.open(); 
					return;
		}
			
		if (accounting.getAccountingFile() == null || 
				accounting.getAccountingFile().getAccountingRecords() == null || 
				accounting.getAccountingFile().getAccountingRecords().getAccountingRecords() == null ||
				accounting.getAccountingFile().getAccountingRecords().getAccountingRecords().isEmpty()) {
				
				MessageBox dialog =  new MessageBox(Display.getDefault().getActiveShell(), SWT.ICON_ERROR | SWT.OK);
				dialog.setText("Accounting Records missing");
				dialog.setMessage(dialog.getText());
				dialog.open(); 
				return;
		}
		
		String name = accounting.getAccountingFile().getAccountingDelivery().getInvoicingParty().getCode()
				+ "_"
				+ accounting.getAccountingFile().getAccountingDelivery().getInvoiceRecipient().getCode()
				+ "_"
				+ accounting.getAccountingFile().getAccountingDelivery().getId();
	
        final String path = getFilePath(name);
		if (path == null || path.length() == 0) {
			return;
		}

		Accounting2excelConverter converter = new Accounting2excelConverter(accounting);
		
		
		IRunnableWithProgress operation =	new IRunnableWithProgress() {
			// This is the method that gets invoked when the operation runs.

			public void run(IProgressMonitor monitor) {
				
				try {
					
						monitor.beginTask("Export to Excel file: " + path, 31); 
	
						AccountingUtils.addWorkflowStep("Export started to Excel file: " + path, editor);
											
						monitor.subTask("Converting to Excel");
	
						monitor.subTask("Formatting Excel");	
						Workbook workbook =  converter.convert(monitor);
						
						FileOutputStream outputStream = new FileOutputStream(path);
						monitor.subTask("Writing Excel");	
						workbook.write(outputStream);
						workbook.close();
						outputStream.close();
					
					
						monitor.worked(1);
					
						AccountingUtils.addWorkflowStep("Export completed to Excel file: " + path, editor);
					
					} catch (Exception e) {
						AccountingUtils.addWorkflowStep("Export abandoned to Excel file: " + path, editor);
						AccountingUtils.writeConsoleError("Export failed: " + e.getMessage(), editor);
						AccountingUtils.writeConsoleStackTrace(e, editor);
					
					}  finally {
						monitor.done();
					}
				}
			};

			try {
				// This runs the operation, and shows progress.
				editor.disconnectViews();
			
				new ProgressMonitorDialog(editor.getSite().getShell()).run(true, false, operation);
		
			
			} catch (Exception e) {
				MessageBox dialog =  new MessageBox(editor.getSite().getShell(), SWT.ICON_ERROR | SWT.OK);
				dialog.setText("Export to Excel");
				if (e.getMessage()!= null) {
					dialog.setMessage(e.getMessage());
				} else {
					dialog.setMessage("Export to Excel Error");
					AccountingUtils.writeConsoleStackTrace(e, editor);
				}
				dialog.open(); 
				AccountingEditorPlugin.INSTANCE.log(e);
			} finally {
				editor.reconnectViews();
	 		}
	}

	public String getText() {
		return "Export Excel format";
	}



	private String getFilePath(String name) {
	    Shell shell = Display.getDefault().getActiveShell();
	    shell.open();
	    FileDialog dialog = new FileDialog(shell, SWT.SAVE);
	    dialog.setFilterExtensions(new String[] { "*.xlsx"});  //$NON-NLS-1$
	    
	    String lastPath = getLastPath();
		dialog.setFilterPath(lastPath); 
		
		dialog.setOverwrite(true);
		
		dialog.setFileName(name);
		
	    String path = dialog.open();
	    
	    String directory = path.substring(0, path.lastIndexOf("."));

	    storeLastPath(directory);
	    
	    return path;
    
	}

	private void storeLastPath(String path) {

		// saves plugin preferences at the workspace level
		 IEclipsePreferences prefs =  InstanceScope.INSTANCE.getNode(AccountingEditorPlugin.PLUGIN_ID); // does all the above behind the scenes

		 if (path == null || path.isEmpty()) return;
		 
		  prefs.put("LAST_PATH_EXCEL", path); //$NON-NLS-1$
		  try {
		    // prefs are automatically flushed during a plugin's "super.stop()".
		    prefs.flush();
		  } catch(BackingStoreException e) {
		    // not important
		  }

	}

	private String getLastPath() {

	  IEclipsePreferences prefs = InstanceScope.INSTANCE.getNode(AccountingEditorPlugin.PLUGIN_ID);
	  // you might want to call prefs.sync() if you're worried about others changing your settings
	  return prefs.get("LAST_PATH_EXCEL","c:\\"); //$NON-NLS-1$ //$NON-NLS-2$
	}

	
	

}