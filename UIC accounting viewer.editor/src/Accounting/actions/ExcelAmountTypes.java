package Accounting.actions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

import Accounting.AccountedAmount;
import Accounting.AccountingViewerData;


public class ExcelAmountTypes {

	private static ExcelAmountTypes me = null;
	
	private static AccountingViewerData accounting = null;
	
	public static ArrayList<AmountType> amountTypes = new ArrayList<AmountType>();
	
	public static HashMap<AmountType,String> amountTypeColumnNames = new HashMap<AmountType,String>();
	
	private static class AmountType {

		public boolean isAfterSalesFee = false;
		public boolean isCommission = false;
		public boolean isGrossAmount = false;
		
		public AmountType (boolean isAfterSalesFee, boolean isCommission, boolean isGrossAmount){
			this.isAfterSalesFee = isAfterSalesFee;
			this.isCommission = isCommission;
			this.isGrossAmount = isGrossAmount;			
		}
		
	    @Override
	    public int hashCode() {
	        return Objects.hash(isAfterSalesFee,isCommission,isGrossAmount);
	    }
		
		@Override
		public boolean equals(Object o) {
			
			AmountType ft2 = (AmountType) o;
			
			if ( this.isAfterSalesFee != ft2.isAfterSalesFee    ||
				 this.isCommission    != ft2.isCommission   ||
				 this.isGrossAmount   != ft2.isGrossAmount ) {
				 return false;
			}
			return true;
		}

	}
	
	public static ExcelAmountTypes getInstance() {
		if (me == null) {
			me = new ExcelAmountTypes();
		}
		return me;
	}

	private ExcelAmountTypes() {
	
	}
	
	
	
	public void populate(AccountingViewerData accounting) {
		
		
		me.accounting = accounting;
		
		AmountType amountType = null;
		
		amountType = new AmountType(false,false,true);
		amountTypes.add(amountType);
		amountTypeColumnNames.put(amountType, "GrossAmount Product Price");
		
		amountType = new AmountType(false,true,true);
		amountTypes.add(amountType);
		amountTypeColumnNames.put(amountType, "Commission on GrossAmount Product Price");	
		
		amountType = new AmountType(true,false,false);
		amountTypes.add(amountType);
		amountTypeColumnNames.put(amountType, "After Sales Fee");		
		
		amountType = new AmountType(true,true,false);
		amountTypes.add(amountType);
		amountTypeColumnNames.put(amountType, "Commission on After Sales Fee");			

		amountType = new AmountType(true,false,true);
		amountTypes.add(amountType);
		amountTypeColumnNames.put(amountType, "After Sales Fee Gross Amount");		
		
		amountType = new AmountType(false,true,false);
		amountTypes.add(amountType);
		amountTypeColumnNames.put(amountType, "Commission no indication on fee or gross amount");		

		amountType = new AmountType(true,true,true);
		amountTypes.add(amountType);
		amountTypeColumnNames.put(amountType, "Commission on After Sales Fee Gross Amount");	

		amountType = new AmountType(false,false,false);
		amountTypes.add(amountType);
		amountTypeColumnNames.put(amountType, "invalid data (fff)");
		
	}

	




	public int getColumn (AccountedAmount amount) {
		
		for (AmountType type : amountTypes) {
			
			if (   amount.isFee() == type.isAfterSalesFee
			    && amount.isCommission() == type.isCommission
				&& amount.isGrossAmount() == type.isGrossAmount){
			    return 		amountTypes.indexOf(type);
			}
		}
		
		
		return 0;
	};
	
	public ArrayList<String> getColumnNames(){
		
		ArrayList<String> names = new ArrayList<String>();
		
		for (AmountType type : amountTypes) {
			
			names.add(amountTypeColumnNames.get(type));
		}
		
		
		return names;
		
	}

	
}
