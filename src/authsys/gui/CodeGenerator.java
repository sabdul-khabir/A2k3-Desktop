/**CodeGenerator.java
 * This object is used to transform the psudocode from the input area in the
 * authoring system to C++ code. This object then uses the CodeGenWin object
 * to output the C++ code to a popup text area.
 */

package authsys.gui;

import java.util.*;
import javax.swing.*;
import java.awt.*;
import authsys.gui.CodeGenWin;


public class CodeGenerator
{
	private String cCode, indent;
	private int indentSize, indentAmount, originalNumberTokens;
	private boolean addCloseBrace, beginFunction, elseStatementFlag;
	private int arrIndex, numberTokens;
	private String[][] variableArray;//[type][name]
	private StringTokenizer alCode;

	public CodeGenerator(String pseudoCode)
	{
		/**break up pseudoCode into lines*/
	      	StringTokenizer variableTypes  = new StringTokenizer(pseudoCode, "\n");
              	alCode = new StringTokenizer(pseudoCode, "\n");
	      	numberTokens = alCode.countTokens(); //count the number of newlines in string\
	      	originalNumberTokens = numberTokens; // needed to reset when calling convert al recursively
	  
	  	//initialize variables
	  	initializeVariables();
	
		/**call getVariableTypes function for every line of pseudocode*/
	  	for (int j = 0; j < numberTokens; j++)
	    	{
	  	      getVariableTypes(variableTypes.nextToken());
	  	      arrIndex++;
	        }


          	String theToken = "";
	  	/**call conversion function for every line of pseudocode*/
	  	for (int i = 0; i < numberTokens; i++)
	  	{     
			theToken = alCode.nextToken();
			convertAlCode(theToken);
		}

	  	/**open a text area with C code*/
	  	CodeGenWin c = new CodeGenWin(cCode);

	}

	public void initializeVariables()
	{
	  	cCode = "";
	  	indentSize = 0;
	  	addCloseBrace = false;
	  	arrIndex = 0;
	  	variableArray = new String[numberTokens][2];
	
	  	// initialize variableArray
	  	for (int row = 0; row < variableArray.length; row++)
	  	{
	  		variableArray[row][0] = "TYPE";
	  	   	variableArray[row][1] = "VARIABLE";
	  	}

	  	/**** testing variableArray ***/
	  	String var = " c ";
      	  	System.out.println(var);
	  	var = searchArrayType(var);
     	  	System.out.println(var + " \n");
	  	/********/

	  	beginFunction = false;
		indentAmount = 3;
		elseStatementFlag = false;
	}
		
    	public void getVariableTypes(String variableLine)
	{/* Need to get variable types first since functions
	  * can be declared at the top and the variable at the
	  * bottom of the AL pseudo code */


		variableLine = variableLine.trim();//trim white space from front and back of line
		//Type conversions
		if(variableLine.startsWith("integer"))
		{
			variableArray[arrIndex][0] = "int"; //Puts in type in array
			int equalSign = variableLine.indexOf("=",7);
			int space = variableLine.indexOf(" ",7);
			int endline = variableLine.indexOf("\n",7);
			if(equalSign != -1)
				variableArray[arrIndex][1] = variableLine.substring(7, equalSign);//puts in name
			else if(space != -1)
				variableArray[arrIndex][1] = variableLine.substring(7, space);//puts in name
			else if(endline != -1)
				variableArray[arrIndex][1] = variableLine.substring(7, endline);//puts in name
		}
		if(variableLine.startsWith("real"))
		{
			variableArray[arrIndex][0] = "real"; //Puts in type in array
			int equalSign = variableLine.indexOf("=",4);
			int space = variableLine.indexOf(" ",4);
			int endline = variableLine.indexOf("\n",4);
			if(equalSign != -1)
				variableArray[arrIndex][1] = variableLine.substring(4, equalSign);//puts in name
			else if(space != -1)
				variableArray[arrIndex][1] = variableLine.substring(4, space);//puts in name
			else if(endline != -1)
				variableArray[arrIndex][1] = variableLine.substring(4, endline);//puts in name

		}
		if(variableLine.startsWith("char"))
		{
			variableArray[arrIndex][0] = "char"; //Puts in type in array
			int equalSign = variableLine.indexOf("=",4);
			int space = variableLine.indexOf(" ",4);
			int endline = variableLine.indexOf("\n",4);
			if(equalSign != -1)
				variableArray[arrIndex][1] = variableLine.substring(4, equalSign);//puts in name
			else if(space != -1)
				variableArray[arrIndex][1] = variableLine.substring(4, space);//puts in name
			else if(endline != -1)
				variableArray[arrIndex][1] = variableLine.substring(4, endline);//puts in name

		}
		if(variableLine.startsWith("string"))
		{
			variableArray[arrIndex][0] = "string"; //Puts in type in array
			int equalSign = variableLine.indexOf("=",6);
			int space = variableLine.indexOf(" ",6);
			int endline = variableLine.indexOf("\n",6);
			if(equalSign != -1)
				variableArray[arrIndex][1] = variableLine.substring(6, equalSign);//puts in name
			else if(space != -1)
				variableArray[arrIndex][1] = variableLine.substring(6, space);//puts in name
			else if(endline != -1)
				variableArray[arrIndex][1] = variableLine.substring(6, endline);//puts in name

		}
		if(variableLine.startsWith("boolean"))
		{
			variableArray[arrIndex][0] = "bool"; //Puts in type in array
			int equalSign = variableLine.indexOf("=",7);
			int space = variableLine.indexOf(" ",7);
			int endline = variableLine.indexOf("\n",7);
			if(equalSign != -1)
				variableArray[arrIndex][1] = variableLine.substring(7, equalSign);//puts in name
			else if(space != -1)
				variableArray[arrIndex][1] = variableLine.substring(7, space);//puts in name
			else if(endline != -1)
				variableArray[arrIndex][1] = variableLine.substring(7, endline);//puts in name
		}

      	}
	
    	public void convertAlCode(String pseudoLine)
	{
		pseudoLine = pseudoLine.trim();//trim white space from front and back of line
		indent = "";//reset indent
		for(int i=0; i < indentSize; i++)//adjust proper indentation
			indent += " ";
		cCode += indent;//add proper indentation to each line of C code

		
		
		/** Special cases and operations*/
		if(addCloseBrace)//add closing braces to functions and control statements
		{
			cCode = cCode.trim();
			cCode += "\n"+indent+"}\n";
			addCloseBrace = false;
		}
	 	if(pseudoLine.length() == 0)
			return;

		
		/**Type conversions*/
		else if(pseudoLine.startsWith("integer"))
		{
			cCode += "int";
			cCode += pseudoLine.substring(7, pseudoLine.length());
			cCode += ";\n";
		}
		else if(pseudoLine.startsWith("real"))
		{
			cCode += pseudoLine;
			cCode += ";\n";
		}
		else if(pseudoLine.startsWith("char"))
		{
			cCode += pseudoLine;
			cCode += ";\n";
		}
		else if(pseudoLine.startsWith("string"))
		{
			cCode += pseudoLine;
			cCode += ";\n";
		}
		else if(pseudoLine.startsWith("boolean"))
		{
			cCode += "bool";
			cCode += pseudoLine.substring(7, pseudoLine.length());
			cCode += ";\n";
		}
		/**Statement conversions*/
		else if(pseudoLine.startsWith("if"))
		{
			cCode += pseudoLine+"\n"+indent+"{\n";
			indentSize = indentSize + indentAmount;
		}
		else if(pseudoLine.startsWith("endif"))
		{
			addCloseBrace = true;
			indentSize = indentSize - indentAmount;
			convertAlCode("");
		}
		else if(pseudoLine.equals("else") && !elseStatementFlag)//checks if pseudoLine is an else statement
		{
			elseStatementFlag = true;
			addCloseBrace = true;
			indentSize = indentSize - indentAmount;
			convertAlCode("else");
		}
		else if(pseudoLine.equals("else") && elseStatementFlag)//check for the recursive else
		{
			elseStatementFlag = false;
			cCode += "else" + "\n"+indent+"{\n";
			indentSize = indentSize + indentAmount;
		}
		else if(pseudoLine.startsWith("while"))
		{
			cCode += pseudoLine;
			cCode += "\n"+indent+"{\n";
			indentSize = indentSize + indentAmount;
		}
		else if(pseudoLine.startsWith("endwhile"))
		{
			addCloseBrace = true;
			indentSize = indentSize - indentAmount;
			convertAlCode("");
		}
		else if(pseudoLine.startsWith("start"))
		{
			cCode += "int main()\n{\n";
			indentSize = indentSize + indentAmount;
		}
		else if(pseudoLine.equals("end"))
		{
			cCode += "return 0;\n}\n";
			indentSize = indentSize - indentAmount;
		}
		else if(pseudoLine.startsWith("//"))
		{
			cCode += pseudoLine;
			cCode += "\n";
		}
		else if(pseudoLine.startsWith("endfunction"))
		{
			cCode += "\n}\n";
			indentSize = indentSize - indentAmount;
		}
		
		/*removing AL specific code*/
		else if(pseudoLine.endsWith("randomize()"))
			return;
		
		/*functions need to be implemented under here*/
		else if(pseudoLine.equals("beginfunction"))
		{
			beginFunction = true;
			numberTokens = originalNumberTokens - 1;  
			convertAlCode(alCode.nextToken());
		}
		else if(beginFunction)
		{
			beginFunction = false;//reset beginFunction
			indentSize = indentSize + indentAmount;//indent everything inside function
			
			cCode += "void ";
			int openP = pseudoLine.indexOf("(", 0);
			cCode += pseudoLine.substring(0, openP+1);
			
			//loop through all variable parameters in function
			int comma = pseudoLine.indexOf(",", openP);//check for first comma
		        int lastComma = comma;
			while(comma != -1)
			{
				String var = pseudoLine.substring(openP+1, comma);
				String typeReturn = searchArrayType(var);
				cCode += typeReturn + " "+ var + ", ";
				comma = pseudoLine.indexOf(",", comma + 1);//checking for next comma
				if(comma != -1)
					lastComma = comma;
			}
			int closeP = pseudoLine.indexOf(")", 0);
			if(lastComma != -1)
			{
				String var = pseudoLine.substring(lastComma+1, closeP);
				String typeReturn = searchArrayType(var);
				cCode += typeReturn + " "+ var + ")\n { \n";
			}
			else
			{
				String var = pseudoLine.substring(openP+1, closeP);
				String typeReturn = searchArrayType(var);
				cCode += typeReturn + " "+ var + ")";
			}
		}


		/* lines that don't need to be changed*/
		else
			cCode += pseudoLine+";\n";
	}
	
	/**
	* returns type from variableArray[type][name], if varName equal [name] in array
	*/
	public String searchArrayType(String varName)
	{
		
		String variable_type = "int"; // returns nothing if not found in array
		varName = varName.trim();
		System.out.println("variableArray.length: " + variableArray.length);

		for (int row = 0; row < variableArray.length; row++) // move up rows
		{
			// to debug PRINTS TO CONSOLE
			System.out.println(row + " : " + variableArray[row][0] + ", " + variableArray[row][1]);


			if ( variableArray[row][1].trim().equals(varName) )  
			{
				variable_type = variableArray[row][0].trim();  //variableArray[type][0]
	  
			}// ends if

       
		} // for

		return variable_type; // returns varible type if exist
	} // searchArrayType
}


