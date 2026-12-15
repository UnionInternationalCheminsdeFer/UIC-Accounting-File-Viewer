package Accounting.actions;

import java.text.DateFormat;
import java.util.Date;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.Enumerator;

import Accounting.AccountedAmount;
import Accounting.AccountingDelivery;
import Accounting.AccountingRecord;
import Accounting.AccountingViewerData;
import Accounting.Carrier;

public class Accounting2excelConverter {

	private AccountingViewerData accounting = null;
	
	public Accounting2excelConverter(AccountingViewerData accounting) {
		this.accounting = accounting;
	}

	public Workbook convert(IProgressMonitor monitor) {

		Workbook workbook = new XSSFWorkbook();
		
		ExcelAmountTypes.getInstance().populate(accounting);

		CellStyle headerStyle = workbook.createCellStyle();
		headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
		headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		headerStyle.setWrapText(true);

		XSSFFont font = ((XSSFWorkbook) workbook).createFont();
		font.setFontName("Arial");
		font.setFontHeightInPoints((short) 16);
		font.setBold(true);
		headerStyle.setFont(font);
		
		CellStyle style = workbook.createCellStyle();
		style.setWrapText(true);
		
     	monitor.subTask("Building Delivery Sheet");
		
		Sheet delivery = workbook.createSheet("Delivery");
		populateDeliverySheet(delivery, style, headerStyle, accounting.getAccountingFile().getAccountingDelivery());

     	monitor.subTask("Building Records Sheet");
     	
		Sheet records = workbook.createSheet("Records");
		populateRecordsSheet(records, style, headerStyle, accounting.getAccountingFile().getAccountingDelivery());

		return workbook;

	}

	private void populateRecordsSheet(Sheet sheet, CellStyle style, CellStyle headerStyle,
			AccountingDelivery accountingDelivery) {
		
		Row header = sheet.createRow(0);
		sheet.setColumnWidth(0, 6000);
		sheet.setColumnWidth(1, 4000);
		
		addCell(header, headerStyle, "Record-Id");
		addCell(header, headerStyle, "Accounting Type");
		addCell(header, headerStyle, "Sales Type");
		addCell(header, headerStyle, "Transaction Time-Stamp");
		addCell(header, headerStyle, "Related Contract");
		addCell(header, headerStyle, "Booking-Id");
		addCell(header, headerStyle, "Booking-Part-Id List");
		addCell(header, headerStyle, "Accounting-Reference List");
		addCell(header, headerStyle, "Ticket-Id List");
		addCell(header, headerStyle, "Fulfillment-Id List");
		addCell(header, headerStyle, "Exchanged-Booking-Id");
		addCell(header, headerStyle, "Number of accounted Items");
		addCell(header, headerStyle, "Fare-Id");
		addCell(header, headerStyle, "Legacy-series-Id");
		addCell(header, headerStyle, "Legacy-tariff-Id");
		addCell(header, headerStyle, "Legacy-class");
		addCell(header, headerStyle, "Legacy-passenger type");
		addCell(header, headerStyle, "Legacy-dialog-number");
		addCell(header, headerStyle, "Sales Channel");
		addCell(header, headerStyle, "Sales Office Id");		
		addCell(header, headerStyle, "Train (if unique)");		
		addCell(header, headerStyle, "First possible Travel Date");		
		addCell(header, headerStyle, "Country of Sale");		
		addCell(header, headerStyle, "Tariff-Id (bilateral)");		
		addCell(header, headerStyle, "Carrier List");		
		addCell(header, headerStyle, "Retailer");		
		addCell(header, headerStyle, "Retailer Code");		
		addCell(header, headerStyle, "International Journey");		
		addCell(header, headerStyle, "Trip Origin");		
		addCell(header, headerStyle, "Trip Destination");	
		addCell(header, headerStyle, "Transaction Standard");			

		for (String amountType : ExcelAmountTypes.getInstance().getColumnNames()) {
			addCell(header, headerStyle,  amountType);
		}
		addCell(header, headerStyle, "Rate");				
		addCell(header, headerStyle, "Currency");	
		addCell(header, headerStyle, "Settlement Value Indicator");	
	
		for (AccountingRecord record: accounting.getAccountingFile().getAccountingRecords().getAccountingRecords()) {
			
			for (AccountedAmount amount : record.getAccountedAmounts().getAccountedAmounts()) {
				addDataRow(sheet, record, amount, style);
			}
			
		}	
	}

	private void populateDeliverySheet(Sheet sheet, CellStyle style, CellStyle headerStyle, AccountingDelivery delivery) {

		
		Row header = sheet.createRow(0);
		sheet.setColumnWidth(0, 6000);
		sheet.setColumnWidth(1, 4000);
		
		addCell(header, headerStyle, "Delivery-Id");
		addCell(header, headerStyle, "Creation date");
		addCell(header, headerStyle, "Start of the settlement period");
		addCell(header, headerStyle, "End of the settlement period");
		addCell(header, headerStyle, "Invoice Recipient");
		addCell(header, headerStyle, "Invoice Recipient code");
		addCell(header, headerStyle, "Invoicing party");
		addCell(header, headerStyle, "Invoicing party code");		
		addCell(header, headerStyle, "Payment type");
		
		
		
		Row data = sheet.createRow(1);
		
		addCell(data, style, delivery.getId());
		addDateCell(data, style, delivery.getCreationDate());
		addDateCell(data, style, delivery.getStartStatementPeriod());
		addDateCell(data, style, delivery.getEndStatementPeriod());
		addCompanyCell(data, style, delivery.getInvoiceRecipient());
		addCompanyCell(data, style, delivery.getInvoicingParty());
		addEnumCell(data, style, delivery.getPaymentType());

		
	}
	
	private void addCompanyCell(Row row, CellStyle style, Carrier company) {
		if (company != null) {
			addCell(row, style, company.getName());
			addCell(row, style, company.getCode());
		} else {
			addEmptyCells(row, style,2);
		}
	}

	private void addEnumCell(Row row, CellStyle style, Enumerator value) {
		if (value != null) {
			addCell(row, style, value.getName());
		} else {
			addEmptyCells(row, style,1);
		}
	}
	

	private void addDateCell(Row row, CellStyle style, Date date) {
		if (date != null) {
			addCell(row, style,DateFormat.getDateTimeInstance().format(date));
		} else {
			addEmptyCells(row, style,1);
		}
	}

	private void addDataRow(Sheet sheet, AccountingRecord record, AccountedAmount amount, CellStyle style) {
	
		int lastRow = sheet.getLastRowNum() + 1;
		Row row = sheet.createRow(lastRow);

		addCell(row, style, record.getId());
		addEnumCell(row, style, record.getAccountingType());
		addEnumCell(row, style, record.getSalesType());	
		if (record.getTransaction() != null) {
			addDateCell(row, style, record.getTransaction().getTransactionTime());
			addCell(row, style, record.getTransaction().getContract());
			addCell(row, style, record.getTransaction().getBookingId());
			addCell(row, style, getListContent(record.getTransaction().getBookingPartIds()));
			addCell(row, style, getListContent(record.getTransaction().getAccountingReferenceIds()));
			addCell(row, style, getListContent(record.getTransaction().getTicketIds()));
			addCell(row, style, getListContent(record.getTransaction().getFulfillmentIds()));
			addCell(row, style, record.getTransaction().getExchangebookingId());
		} else {
			addEmptyCells(row, style,8);
		}
		if (record.getSubject() !=null) {
			addNonZeroIntCell(row, style, record.getSubject().getNumberOfItems());
			addCell(row, style, record.getSubject().getFareId());
			if (record.getSubject().getLegacyDescription() != null) {
				addNonZeroIntCell(row, style, record.getSubject().getLegacyDescription().getSeries());
				addNonZeroIntCell(row, style, record.getSubject().getLegacyDescription().getTariff());
				addEnumCell(row, style, record.getSubject().getLegacyDescription().getClassCode());
				addEnumCell(row, style, record.getSubject().getLegacyDescription().getPassengerType());
				addCell(row, style, record.getSubject().getLegacyDescription().getDialogNumber());
			} else {
				addEmptyCells(row, style,5);
			}
			addEnumCell(row, style, record.getSubject().getSalesChannel());
			addCell(row, style, record.getSubject().getSalesOfficeId());		
			addCell(row, style, record.getSubject().getTrain());		
			addDateCell(row, style, record.getSubject().getTravelDate());		
			if (record.getSubject().getCountryOfSale() != null) {
				addCell(row, style, record.getSubject().getCountryOfSale().getISOcode());	
			} else {
				addEmptyCells(row, style,1);				
			}
			addCell(row, style, record.getSubject().getBilateralTariffIdentifier());		
			addCell(row, style, getCarrierList(record.getSubject().getCarriers()));		
			if (record.getSubject().getRetailer() != null) {
				addCell(row, style, record.getSubject().getRetailer().getName());		
				addCell(row, style, record.getSubject().getRetailer().getCode());	
			} else {
				addEmptyCells(row, style,2);
			}
			addBooleanCell(row, style, record.getSubject().getInternationalJourney());		
			addCell(row, style, record.getSubject().getTripOrigin());		
			addCell(row, style, record.getSubject().getTripDestination());	
		} else {
			addEmptyCells(row, style, 19);
		}
		addCell(row, style, record.getTransactionStandard().getName());			

		
		//add amount
		
		int amountColumns = ExcelAmountTypes.getInstance().getColumnNames().size();
		int amountColumn = ExcelAmountTypes.getInstance().getColumn(amount);
		
		for (int i = 0; i < amountColumns; i++ ) {
			
			if (i == amountColumn) {
				
				if (amount.getRate() != null) {
					addCell(row, style, amount.getAmount().toString());
				} else {
					addEmptyCells(row, style,1);
				}

			} else {
				addEmptyCells(row, style, 1);
			}
			
		}
		
		
		if (amount.getRate() != null) {
			addCell(row, style, amount.getRate().toString());
		} else {
			addEmptyCells(row, style,1);
		}
		
		if (amount.getCurrency() != null) {
			addCell(row, style, amount.getCurrency().getIsoCode());
		} else {
			addEmptyCells(row, style,1);
		}	
		
		addEnumCell(row, style, amount.getSettlementValueIndicator());

	}

	private void addBooleanCell(Row row, CellStyle style, Boolean flag) {
		int lastCell = row.getLastCellNum();
		if (lastCell < 0){
			lastCell = 0;
		}
		Cell cell = row.createCell(lastCell);
		if (flag != null) {
			cell.setCellValue(flag);
		}
		cell.setCellStyle(style);	
	}

	private String getCarrierList(EList<Carrier> carriers) {
		if (carriers == null || carriers.isEmpty()) {
			return null;
		}
		
		if (carriers.size() == 1) {
			return carriers.getFirst().getCode();
		}
		
		StringBuffer sb = new StringBuffer();
		
		for (Carrier item : carriers) {
			sb.append(" - ").append(item).append('\n');
		}
        String value = sb.toString();
		
		return value.substring(0, value.length() - 1);
	}

	private void addEmptyCells(Row row, CellStyle style, int numberOfCells) {
        for (int i = 0; i <  numberOfCells; i++){
        	addCell(row, style, null);
        }
	}

	private String getListContent(EList<String> items) {
		if (items == null || items.isEmpty()) {
			return null;
		}
		
		if (items.size() == 1) {
			return items.getFirst();
		}
		
		StringBuffer sb = new StringBuffer();
		
		for (String item : items) {
			sb.append(" - ").append(item).append('\n');
		}
        String value = sb.toString();
		
		return value.substring(0, value.length() - 1);
	}

	private void addCell(Row row, CellStyle style, String content) {
		int lastCell = row.getLastCellNum();
		if (lastCell < 0){
			lastCell = 0;
		}
		Cell cell = row.createCell(lastCell);
		if (content != null) {
			cell.setCellValue(content);
		}
		cell.setCellStyle(style);	
	}

	private void addNonZeroIntCell(Row row, CellStyle style, int content) {
		int lastCell = row.getLastCellNum();
		if (lastCell < 0){
			lastCell = 0;
		}		
		Cell cell = row.createCell(lastCell);
		if (content > 0) {
			cell.setCellValue(content);
		}
		cell.setCellStyle(style);	
	}


}
