# RISC Assembler

A simple custom assembler for a Toy RISC ISA that converts assembly programs into 32-bit machine code.

---

## 🚀 What it does

- Parses `.data` and `.text` sections  
- Builds a symbol table for labels  
- Encodes instructions (R/I/branch types)  
- Computes branch and jump offsets  
- Generates a binary object file  

---

## ▶️ Run

Compile:
javac main/Main.java generic/*.java configuration/*.java

Run:
java main.Main input.asm output.bin

---

## 📝 Example

.data  
a: 10  

.text  
main:  
addi %x0 5 %x1  
end  

---

## 📦 Output

- Header (first instruction address)  
- Data section  
- 32-bit encoded instructions  

---

## 🧠 Concepts

ISA, assembler design, symbol tables, bit-level encoding  

---

## 👨‍💻 Author

Harsh Vats  
https://github.com/dev-harshvats
