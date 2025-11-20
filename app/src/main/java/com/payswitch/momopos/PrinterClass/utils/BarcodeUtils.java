package com.payswitch.momopos.PrinterClass.utils;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.android.print.sdk.Barcode;
import com.android.print.sdk.PrinterConstants.BarcodeType;
import com.android.print.sdk.PrinterConstants.Command;
import com.android.print.sdk.PrinterInstance;
import com.payswitch.momopos.R;

public class BarcodeUtils
{
	private int bCodeid=0;
	private int bTypeid=1;
	private String barName;

	 public void selectBarCode(final Context context, final PrinterInstance mPrinter,
							   String reason,
                               String description,
							   String merchant_id,
							   String netork_operator,
							   String subscriber_number,
							   String transaction_id,
							   String amount,
							   String name
	         )
     {
    		 onStart(context,mPrinter,
				 reason,
				 description,
				 merchant_id,
				 netork_operator,
				 subscriber_number,
				 transaction_id,
				 amount,
				 name
				 );
     }

      public void spinnerFl(Spinner code_types,Context context)
      {
    	 if(bTypeid==1)
    	 {
    	  ArrayAdapter<CharSequence> codetypes =ArrayAdapter.createFromResource(context,R.array.barcode1, android.R.layout.simple_spinner_item);
          code_types.setAdapter(codetypes);
    	 }else
    	 {
    		 ArrayAdapter<CharSequence> codetypes =ArrayAdapter.createFromResource(context,R.array.barcode2, android.R.layout.simple_spinner_item);
             code_types.setAdapter(codetypes);
    	 }
      }

      public void onStart(
			  final Context context,
			  final PrinterInstance mPrinter,
			  String reason,
			  String description,
			  String merchant_id,
			  String netork_operator,
			  String subscriber_number,
			  String transaction_id,
			  String amount,
			  String name ){
			  byte type=7;
			  int num=6;
			  int num1=0;
			  if(bTypeid==1)
			  {
				  num=150;
				  num1=2;
				  switch(bCodeid)
				  {
					  case 0:
						  type=BarcodeType.CODE39;
						  barName="BarcodeType.CODE39";
						  break;
					  case 1:
						  type=BarcodeType.CODABAR;
						  barName="BarcodeType.CODABAR";
						  break;
					  case 2:
						  type=BarcodeType.ITF;
						  barName="BarcodeType.ITF";

						  break;
					  case 3:
						  type=BarcodeType.CODE93;
						  barName="BarcodeType.CODE93";
						  break;
					  case 4:
						  type=BarcodeType.CODE128;
						  barName="BarcodeType.CODE128";
						  break;
					  case 5:
						  type=BarcodeType.UPC_A;
						  barName="BarcodeType.UPC_A";
						  break;
					  case 6:
						  type=BarcodeType.UPC_E;
						  barName="BarcodeType.UPC_E";
						  break;
					  case 7:
						  type=BarcodeType.JAN13;
						  barName="BarcodeType.JAN13";
						  break;
					  case 8:
						  type=BarcodeType.JAN8;
						  barName="BarcodeType.JAN8";
						  break;
					  case 9:
						  type=100;
						  barName="All Types";
						  break;
				  }
			  }else
			  {
				  num=3;
				  num1=6;
				  switch(bCodeid)
				  {
					  case 0:
						  type=BarcodeType.PDF417;
						  barName="BarcodeType.PDF417";
						  break;
					  case 1:
						  type=BarcodeType.QRCODE;
						  barName="BarcodeType.QRCODE";
						  break;
					  case 2:
						  type=BarcodeType.DATAMATRIX;
						  barName="BarcodeType.DATAMATRIX";
						  break;
					  case 3:
						  type=100;
						  barName="All Types";
						  break;
				  }
			  }

		  StringBuffer sb = new StringBuffer();

		  mPrinter.setPrinter(Command.ALIGN, Command.ALIGN_CENTER);
		  mPrinter.setCharacterMultiple(1, 1);
		  mPrinter.printText("Payment Receipt" + "\n\n");

		  mPrinter.setPrinter(Command.ALIGN, Command.ALIGN_LEFT);
		  // 字号使用默认
		  mPrinter.setCharacterMultiple(0, 0);

		  sb.append("Merchant name: " + name+"\n");
		  sb.append("Merchant id: " + merchant_id+"\n");
		  sb.append("Transaction id: " + transaction_id+"\n");
		  sb.append("Subscriber's number: " + subscriber_number+"\n");
		  sb.append("Amount : " + amount+"\n");
		  sb.append("Operator: " + netork_operator+"\n");
		  sb.append(reason+"\n");
		  sb.append("Description: " + description+"\n");
		  sb.append("==============================\n");

		  Barcode barcode7 = new Barcode(BarcodeType.ITF, 2, 63, 2, transaction_id);
		  mPrinter.printText(sb.toString());

		  mPrinter.setPrinter(Command.ALIGN, Command.ALIGN_CENTER);
		  mPrinter.printText("Merchant Copy" + "\n\n");
		  mPrinter.printBarCode(barcode7);
		  mPrinter.printText("Thank you" + "\n\n");
		  mPrinter.setPrinter(Command.ALIGN, Command.ALIGN_CENTER);
		  sb.append("Thank you "+ "\n\n\n");
		  mPrinter.setCharacterMultiple(0, 1);
		  mPrinter.setFont(0, 0, 0, 0);
		  mPrinter.setPrinter(Command.PRINT_AND_WAKE_PAPER_BY_LINE, 3);
	  }


	public void selectBarCodes(final Context context, final PrinterInstance mPrinter,
							  String reason,
							  String description,
							  String merchant_id,
							  String netork_operator,
							  String subscriber_number,
							  String transaction_id,
							  String amount,
							  String name
	)
	{
		onStartCustomer(context,mPrinter,
				reason,
				description,
				merchant_id,
				netork_operator,
				subscriber_number,
				transaction_id,
				amount,
				name
		);
	}

	public void onStartCustomer(
			final Context context,
			final PrinterInstance mPrinter,
			String reason,
			String description,
			String merchant_id,
			String netork_operator,
			String subscriber_number,
			String transaction_id,
			String amount,
			String name ){
		byte type=7;
		int num=6;
		int num1=0;
		if(bTypeid==1)
		{
			num=150;
			num1=2;
			switch(bCodeid)
			{
				case 0:
					type=BarcodeType.CODE39;
					barName="BarcodeType.CODE39";
					break;
				case 1:
					type=BarcodeType.CODABAR;
					barName="BarcodeType.CODABAR";
					break;
				case 2:
					type=BarcodeType.ITF;
					barName="BarcodeType.ITF";

					break;
				case 3:
					type=BarcodeType.CODE93;
					barName="BarcodeType.CODE93";
					break;
				case 4:
					type=BarcodeType.CODE128;
					barName="BarcodeType.CODE128";
					break;
				case 5:
					type=BarcodeType.UPC_A;
					barName="BarcodeType.UPC_A";
					break;
				case 6:
					type=BarcodeType.UPC_E;
					barName="BarcodeType.UPC_E";
					break;
				case 7:
					type=BarcodeType.JAN13;
					barName="BarcodeType.JAN13";
					break;
				case 8:
					type=BarcodeType.JAN8;
					barName="BarcodeType.JAN8";
					break;
				case 9:
					type=100;
					barName="All Types";
					break;
			}
		}else
		{
			num=3;
			num1=6;
			switch(bCodeid)
			{
				case 0:
					type=BarcodeType.PDF417;
					barName="BarcodeType.PDF417";
					break;
				case 1:
					type=BarcodeType.QRCODE;
					barName="BarcodeType.QRCODE";
					break;
				case 2:
					type=BarcodeType.DATAMATRIX;
					barName="BarcodeType.DATAMATRIX";
					break;
				case 3:
					type=100;
					barName="All Types";
					break;
			}
		}

		StringBuffer sb = new StringBuffer();

		mPrinter.setPrinter(Command.ALIGN, Command.ALIGN_CENTER);
		mPrinter.setCharacterMultiple(1, 1);
		mPrinter.printText("Payment Receipt" + "\n\n");

		mPrinter.setPrinter(Command.ALIGN, Command.ALIGN_LEFT);
		// 字号使用默认
		mPrinter.setCharacterMultiple(0, 0);

		sb.append("Merchant name: " + name+"\n");
		sb.append("Merchant id: " + merchant_id+"\n");
		sb.append("Transaction id: " + transaction_id+"\n");
		sb.append("Subscriber's number: " + subscriber_number+"\n");
		sb.append("Amount : " + amount+"\n");
		sb.append("Operator: " + netork_operator+"\n");
		sb.append(reason+"\n");
		sb.append("Description: " + description+"\n");
		sb.append("==============================\n");

		Barcode barcode7 = new Barcode(BarcodeType.ITF, 2, 63, 2, transaction_id);
		mPrinter.printText(sb.toString());

		mPrinter.setPrinter(Command.ALIGN, Command.ALIGN_CENTER);
		mPrinter.printText("Customer Copy" + "\n\n");
		mPrinter.printBarCode(barcode7);
		mPrinter.printText("Thank you" + "\n\n");
		mPrinter.setPrinter(Command.ALIGN, Command.ALIGN_CENTER);
		sb.append("Thank you "+ "\n\n\n");
		mPrinter.setCharacterMultiple(0, 1);
		mPrinter.setFont(0, 0, 0, 0);
		mPrinter.setPrinter(Command.PRINT_AND_WAKE_PAPER_BY_LINE, 3);
	}
}