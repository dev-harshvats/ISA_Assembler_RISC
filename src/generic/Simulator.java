package generic;

import java.io.*;
import java.nio.ByteBuffer;
import generic.Operand.OperandType;
import java.util.HashMap;

public class Simulator {

	static FileInputStream inputcodeStream = null;

	public static void setupSimulation(String assemblyProgramFile) {
		int firstCodeAddress = ParsedProgram.parseDataSection(assemblyProgramFile);
		ParsedProgram.parseCodeSection(assemblyProgramFile, firstCodeAddress);
		ParsedProgram.printState();
	}

	public static void assemble(String objectProgramFile) {

		HashMap<String, String> opCode = new HashMap<String, String>() {
			{
				put("add", "00000");
				put("sub", "00010");
				put("mul", "00100");
				put("div", "00110");
				put("and", "01000");
				put("or", "01010");
				put("xor", "01100");
				put("slt", "01110");
				put("sll", "10000");
				put("srl", "10010");
				put("sra", "10100");
				put("addi", "00001");
				put("subi", "00011");
				put("muli", "00101");
				put("divi", "00111");
				put("andi", "01001");
				put("ori", "01011");
				put("xori", "01101");
				put("slti", "01111");
				put("slli", "10001");
				put("srli", "10011");
				put("srai", "10101");
				put("load", "10110");
				put("store", "10111");
				put("beq", "11001");
				put("bne", "11010");
				put("blt", "11011");
				put("bgt", "11100");
				put("jmp", "11000");
				put("end", "11101");
			}
		};
		// TODO your assembler code

		// 1. open the objectProgramFile in binary mode
		try (FileOutputStream fout = new FileOutputStream(objectProgramFile);) {

			// 2. write the firstCodeAddress to the file
			byte[] abc = ByteBuffer.allocate(4).putInt(ParsedProgram.firstCodeAddress).array();
			fout.write(abc);

			// 3. write the data to the file
			for (int i = 0; i < ParsedProgram.data.size(); i++) {
				byte[] temp = ByteBuffer.allocate(4).putInt(ParsedProgram.data.get(i)).array();
				fout.write(temp);
			}

			// 4. assemble one instruction at a time, and write to the file
			for (int i = 0; i < ParsedProgram.code.size(); i++) {
				String operation = ParsedProgram.code.get(i).getOperationType().toString();
				String outline = (opCode.get(operation));

				if (operation.equals("end")) {
					for (int j = 0; j < 27; j++) {
						outline += '0';
					}
				} else if (operation.equals("add") || operation.equals("sub") || operation.equals("mul")
						|| operation.equals("div") || operation.equals("and") || operation.equals("or")
						|| operation.equals("xor") || operation.equals("slt") || operation.equals("sll")
						|| operation.equals("srl") || operation.equals("sra")) {

					if (ParsedProgram.code.get(i).sourceOperand1.operandType.toString().equals("Register")) {
						outline += String
								.format("%5s", Integer.toBinaryString(ParsedProgram.code.get(i).sourceOperand1.value))
								.replace(' ', '0');
					}
					if (ParsedProgram.code.get(i).sourceOperand2.operandType.toString().equals("Register")) {
						outline += String
								.format("%5s", Integer.toBinaryString(ParsedProgram.code.get(i).sourceOperand2.value))
								.replace(' ', '0');
					}
					if (ParsedProgram.code.get(i).destinationOperand.operandType.toString().equals("Register")) {
						outline += String
								.format("%5s",
										Integer.toBinaryString(ParsedProgram.code.get(i).destinationOperand.value))
								.replace(' ', '0');
					}
					outline += "000000000000";
				}

				else if (operation.equals("beq") || operation.equals("bgt") || operation.equals("bne")
						|| operation.equals("blt")) {
					if (ParsedProgram.code.get(i).sourceOperand1.operandType.toString().equals("Register")) {
						outline += String
								.format("%5s", Integer.toBinaryString(ParsedProgram.code.get(i).sourceOperand1.value))
								.replace(' ', '0');
					}
					if (ParsedProgram.code.get(i).sourceOperand2.operandType.toString().equals("Register")) {
						outline += String
								.format("%5s", Integer.toBinaryString(ParsedProgram.code.get(i).sourceOperand2.value))
								.replace(' ', '0');
					}
					int funcAddr = 0;
					if (ParsedProgram.code.get(i).destinationOperand.operandType == OperandType.Label) {
						funcAddr = ParsedProgram.symtab.get(ParsedProgram.code.get(i).destinationOperand.labelValue);
					} else if (ParsedProgram.code.get(i).destinationOperand.operandType == OperandType.Immediate) {
						funcAddr = ParsedProgram.code.get(i).destinationOperand.value;
					}

					int newPC = ParsedProgram.code.get(i).programCounter;
					int netOffset = funcAddr - newPC;
					if (netOffset >= 0) {
						String offsetBinary = Integer.toBinaryString(netOffset);
						if (17 - offsetBinary.length() != 0) {
							for (int j = 0; j < 17 - offsetBinary.length(); j++) {
								outline += '0';
							}
						}
						outline += offsetBinary;

					} else {
						String offsetBinary = Integer.toBinaryString(netOffset);
						String subOffset = offsetBinary.substring(15, 32);
						outline += subOffset;
					}
				}

				else if (operation.equals("jmp")) {
					outline += "00000";
					int funcAddr = 0;
					if (ParsedProgram.code.get(i).destinationOperand.operandType == OperandType.Label) {
						funcAddr = ParsedProgram.symtab.get(ParsedProgram.code.get(i).destinationOperand.labelValue);
					} else if (ParsedProgram.code.get(i).destinationOperand.operandType == OperandType.Immediate) {
						funcAddr = ParsedProgram.code.get(i).destinationOperand.value;
					}
					int newPC = ParsedProgram.code.get(i).programCounter;
					int netOffset = funcAddr - newPC;
					if (netOffset >= 0) {
						String offsetBinary = Integer.toBinaryString(netOffset);
						if (22 - offsetBinary.length() != 0) {
							for (int j = 0; j < 22 - offsetBinary.length(); j++) {
								outline += '0';
							}
						}
						outline += offsetBinary;

					} else {
						String offsetBinary = Integer.toBinaryString(netOffset);
						String subOffset = offsetBinary.substring(10, 32);
						outline += subOffset;
					}

				}

				else if (operation.equals("load") || operation.equals("store")) {
					if (ParsedProgram.code.get(i).sourceOperand1.operandType.toString().equals("Register")) {
						outline += String
								.format("%5s", Integer.toBinaryString(ParsedProgram.code.get(i).sourceOperand1.value))
								.replace(' ', '0');
					}
					if (ParsedProgram.code.get(i).destinationOperand.operandType.toString().equals("Register")) {
						outline += String
								.format("%5s",
										Integer.toBinaryString(ParsedProgram.code.get(i).destinationOperand.value))
								.replace(' ', '0');
					}

					if (ParsedProgram.code.get(i).sourceOperand2.operandType.toString().equals("Label")) {
						String labelAddr = String
								.format("%5s",
										Integer.toBinaryString(ParsedProgram.symtab
												.get(ParsedProgram.code.get(i).sourceOperand2.labelValue)))
								.replace(' ', '0');
						if (labelAddr.length() != 17) {
							for (int j = 0; j < 17 - labelAddr.length(); j++) {
								outline += "0";
							}
						}
						outline += labelAddr;
					}
					if (ParsedProgram.code.get(i).sourceOperand2.operandType.toString().equals("Immediate")) {
						String labelAddr = Integer.toBinaryString(ParsedProgram.code.get(i).sourceOperand2.value);
						if (labelAddr.length() != 17) {
							for (int j = 0; j < 17 - labelAddr.length(); j++) {
								outline += "0";
							}
						}
						outline += labelAddr;
					}

				} else if (operation.equals("addi") || operation.equals("subi") || operation.equals("muli")
						|| operation.equals("divi") || operation.equals("andi") || operation.equals("ori")
						|| operation.equals("xori") || operation.equals("slti") || operation.equals("slli")
						|| operation.equals("srli") || operation.equals("srai")) {
					if (ParsedProgram.code.get(i).sourceOperand1.operandType.toString().equals("Register")) {
						outline += String
								.format("%5s",
										Integer.toBinaryString(ParsedProgram.code.get(i).sourceOperand1.value))
								.replace(' ', '0');
					}
					if (ParsedProgram.code.get(i).destinationOperand.operandType.toString().equals("Register")) {
						outline += String
								.format("%5s",
										Integer.toBinaryString(ParsedProgram.code.get(i).destinationOperand.value))
								.replace(' ', '0');
					}
					if (ParsedProgram.code.get(i).sourceOperand2.operandType.toString().equals("Immediate")) {
						String labelAddr = Integer.toBinaryString(ParsedProgram.code.get(i).sourceOperand2.value);
						if (labelAddr.length() != 17) {
							for (int j = 0; j < 17 - labelAddr.length(); j++) {
								outline += "0";
							}
						}
						outline += labelAddr;
					}
				}
				int temp = (int) Long.parseLong(outline, 2);
				byte[] addToFile = ByteBuffer.allocate(4).putInt(temp).array();
				fout.write(addToFile);
			}

			// 5. close the file
			fout.close();
		} catch (FileNotFoundException e) {
			System.out.println(e);
		} catch (IOException e) {
			System.out.println(e);
		}
	}
}
