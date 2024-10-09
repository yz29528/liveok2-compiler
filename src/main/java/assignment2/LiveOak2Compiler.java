package assignment2;

import edu.utexas.cs.sam.io.SamTokenizer;
import edu.utexas.cs.sam.io.Tokenizer;
import edu.utexas.cs.sam.io.Tokenizer.TokenType;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class LiveOak2Compiler
{


	//java -jar compiler.jar test1.lo output.sam
	public static void main(String[] args) throws IOException {
		String fileName = args[0];
		String outputFileName = args[1];
		String pgm = compiler(fileName);

		File file = new File(outputFileName);
		if (file.createNewFile()) {
			System.out.println("创建文件成功！");
		} else {
			System.out.println("文件已经存在不需要重复创建");
		}
		// 使用FileWriter写文件
		try (FileWriter writer = new FileWriter(file)) {
			writer.write(pgm);
			writer.flush();
		}
	}
	static String compiler(String fileName) 
	{
		//returns SaM code for program in file
		SamTokenizer f=null;
		try
		{
			 f = new SamTokenizer(fileName, SamTokenizer.TokenizerOptions.PROCESS_STRINGS);
		}
		catch (Exception e)
		{
			System.out.println(e.getMessage());
			System.out.println("Fatal error: could not compile program");
			return "STOP\n";
		}
		TableDrivenPredictiveTable.build();
			//TableDrivenPredictiveTable.print();
			TableDrivenParser parser=new TableDrivenParser();
			return parser.compile(f,fileName);
			//String pgm = getProgram(f);
			//return pgm;
}

	static String getProgram(SamTokenizer f)
	{
		try
		{
			String pgm= "";
			while(f.peekAtKind()!=TokenType.EOF)
			{
				pgm+= getMethod(f);
			}
			return pgm;
		}
		catch(Exception e)
		{
			System.out.println("Fatal error: could not compile program");
			return "STOP\n";
		}		
	}

	static String getMethod(SamTokenizer f)
	{
		//TODO: add code to convert a method declaration to SaM code.
		//TODO: add appropriate exception handlers to generate useful error msgs.
		f.check("int"); //must match at begining
		String methodName = f.getString(); 
		f.check ("("); // must be an opening parenthesis
		String formals = getFormals(f);
		f.check(")");  // must be an closing parenthesis
		//You would need to read in formals if any
		//And then have calls to getDeclarations and getStatements.
		return null;
	}



	//the generation of codes
	static String getExp(SamTokenizer f) 
	{
			  switch (f.peekAtKind()) {
				 case INTEGER: //E -> integer
					return "PUSHIMM " + f.getInt() + "\n";
				 case OPERATOR:  
				 {
				 }
				 default:   return "ERROR\n";
			  }
	}

	static String getFormals(SamTokenizer f){
			return null;
	}
}
