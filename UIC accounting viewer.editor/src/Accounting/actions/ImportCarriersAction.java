package Accounting.actions;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.util.ArrayList;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.edit.command.AddCommand;
import org.eclipse.emf.edit.command.SetCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.domain.IEditingDomainProvider;
import org.eclipse.jface.dialogs.ProgressMonitorDialog;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.MessageBox;

import Accounting.AccountingFactory;
import Accounting.AccountingPackage;
import Accounting.AccountingViewerData;
import Accounting.Carrier;
import Accounting.Carriers;
import Accounting.nls.NationalLanguageSupport;
import Accounting.presentation.AccountingEditor;
import Accounting.presentation.AccountingEditorPlugin;
import Accounting.utils.AccountingUtils;

public class ImportCarriersAction extends ImportExcelDataAction {


	public ImportCarriersAction(IEditingDomainProvider editingDomainProvider) {
		super(NationalLanguageSupport.ImportCarriersAction_0, editingDomainProvider);
		this.setToolTipText(this.getText());
		setImageDescriptor(AccountingUtils.getImageDescriptor("/icons/importCarriers24.png")); //$NON-NLS-1$
	}
	
	
	protected void run (IStructuredSelection structuredSelection) {
		
		final AccountingViewerData tool = AccountingUtils.getAccounting();
		
		final AccountingEditor editor = AccountingUtils.getActiveEditor(); 
		
		final EditingDomain domain = AccountingUtils.getActiveDomain();
		if (domain == null) return;
		
		if (tool == null) {
			MessageBox dialog =  new MessageBox(Display.getDefault().getActiveShell(), SWT.ICON_ERROR | SWT.OK);
			dialog.setText(NationalLanguageSupport.ImportCarriersAction_1);
			dialog.open(); 
			return;
		}
		
		Workbook workbook = super.getWorkbook(NationalLanguageSupport.ImportCarriersAction_4);

		if (workbook == null) return;

		IRunnableWithProgress operation =	new IRunnableWithProgress() {
			// This is the method that gets invoked when the operation runs.

			public void run(IProgressMonitor monitor) {
				
				try {
					
					monitor.beginTask(NationalLanguageSupport.ImportCarriersAction_5, 4000); 
					
					AccountingUtils.addWorkflowStep("Import of Carriers started", editor);
		
					monitor.subTask(NationalLanguageSupport.ImportCarriersAction_6);
					prepareStructure(tool, domain);
					monitor.worked(10);

					monitor.subTask(NationalLanguageSupport.ImportCarriersAction_7);
			    	Carriers newCarriers = AccountingFactory.eINSTANCE.createCarriers();

			        Sheet sheet = workbook.getSheetAt(0);
			        
			        int firstRow = sheet.getFirstRowNum();
			        int lastRow = sheet.getLastRowNum();
			        
					CompoundCommand command =  new CompoundCommand();
					
					for (int i = firstRow ; i < lastRow + 1 ; i++){
						
						Row row = sheet.getRow(i);
						
						ArrayList<Carrier> carriers = decodeRow(row);
						
						if (carriers != null 
							&& carriers.isEmpty() 
							&&	!carriers.getFirst().getName().startsWith("Organisation Name")) {
							newCarriers.getCarriers().addAll(carriers);	
							monitor.worked(1);
						}
					}
			        
			        int added = 0;
			        int updated = 0; 

			        
					monitor.subTask(NationalLanguageSupport.ImportCarriersAction_8);
					for (Carrier newCarrier : newCarriers.getCarriers()) {
			       	
						
			        	Carrier carrier = AccountingUtils.getCarrier(tool, newCarrier.getCode());
			        	
			        	if (carrier == null) {
			        		Command cmd2 = new AddCommand(domain, tool.getCodeLists().getCarriers().getCarriers(), newCarrier);
			        		command.append(cmd2);
			        		added++;
			        	} else {
			        		Command cmd2 = new SetCommand(domain, carrier, AccountingPackage.Literals.CARRIER__NAME, newCarrier.getName());
			                command.append(cmd2);
			        		Command cmd3 = new SetCommand(domain, carrier, AccountingPackage.Literals.CARRIER__SHORT_NAME, newCarrier.getShortName());
			                command.append(cmd3); 
			                updated++;
			           	}
			        			
			        }
			        
			        if (command != null && !command.isEmpty()) {
			        	domain.getCommandStack().execute(command);
						AccountingUtils.writeConsoleInfo(NationalLanguageSupport.ImportCarriersAction_9 + Integer.toString(added)+")" , editor); //$NON-NLS-2$
						AccountingUtils.writeConsoleInfo(NationalLanguageSupport.ImportCarriersAction_11 + Integer.toString(updated) + ")" , editor); //$NON-NLS-2$
			        }	
					monitor.worked(10);
					
					AccountingUtils.addWorkflowStep("Import of Carriers completed", editor);

					monitor.done();
					
				} catch (Exception e) {
					AccountingUtils.addWorkflowStep("Import of Carriers abandoned", editor);
					AccountingUtils.writeConsoleStackTrace(e, editor);
					return;			
				} finally {
					monitor.done();
				}
			}
		};
		try {
			// This runs the operation, and shows progress.
			editor.disconnectViews();
			new ProgressMonitorDialog(editor.getSite().getShell()).run(true, false, operation);
		} catch (Exception exception) {
			MessageBox dialog =  new MessageBox(Display.getDefault().getActiveShell(), SWT.ICON_ERROR | SWT.OK);
			dialog.setText(NationalLanguageSupport.ImportCarriersAction_13);
			dialog.setMessage(exception.getMessage());
			dialog.open(); 
			AccountingEditorPlugin.INSTANCE.log(exception);
		} finally {
		editor.reconnectViews();
		}

		
	}

	private ArrayList<Carrier> decodeRow(Row row) {
		
		ArrayList<Carrier> carriers = new ArrayList<Carrier>();
		
		Cell carrierCode = row.getCell(3);
		Cell secondCode = row.getCell(4);
		Cell carrierAbbreviation = row.getCell(2);
		Cell carrierName = row.getCell(1);		
		
		Carrier carrier = AccountingFactory.eINSTANCE.createCarrier();
		
		if ( carrierCode.getCellType().equals(CellType.STRING) 
			&&
			 carrierCode.getStringCellValue().length() == 4) {
			carrier.setCode(carrierCode.getStringCellValue());
		} else {
			return null;
		}

		if ( carrierAbbreviation.getCellType().equals(CellType.STRING) 
				&&
			carrierCode.getStringCellValue().length() > 0) {
			carrier.setShortName(carrierAbbreviation.getStringCellValue());
		} 
		
		if ( carrierName.getCellType().equals(CellType.STRING) 
				&&
			 carrierCode.getStringCellValue().length() > 0) {
			 carrier.setName(carrierName.getStringCellValue());
		} 	
		
		carriers.add(carrier);
		
		if (secondCode != null 
			&& secondCode.getStringCellValue() != null 
			&& secondCode.getStringCellValue().length() == 4) {
			
			Carrier carrier2 = AccountingFactory.eINSTANCE.createCarrier();
			
			carrier2.setName(carrier.getName());
			carrier2.setShortName(carrier.getShortName());
			carrier2.setCode(secondCode.getStringCellValue());
			
			carriers.add(carrier2);
		}

		return carriers;
	}

}
