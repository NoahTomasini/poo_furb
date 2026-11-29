package com.example;
import java.io.BufferedReader;
//import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
//import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class App {
	
	public static void main(String[] args) {
		File f = new File("L11_municipios.csv");
		try {
			if (!f.exists()) {
				f.createNewFile();
			}
			// Escrita
//			FileWriter writer = new FileWriter(f);
//			BufferedWriter bufferWriter = new BufferedWriter(writer);
//			bufferWriter.write("teste de texto\n");
//			bufferWriter.write("Oura linha");
//			bufferWriter.close();
			
			// Leitura
			FileReader reader = new FileReader(f);
			BufferedReader bufferedReader = new BufferedReader(reader);
			String linha = bufferedReader.readLine();
			String[] campos;
			while(linha != null) {
				campos = linha.split(";");
				System.out.println(campos[1]);
				linha = bufferedReader.readLine();
			}
			bufferedReader.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public static void main2(String[] args) {
		File f = new File("arquivo.txt");
 
		try {
			if (!f.exists()) {
				f.createNewFile();
			}
			// Escrita
			PrintWriter printer = new PrintWriter(f);
			printer.println("Ola do java");
			printer.println("Este eh o primeiro arquivo");
			printer.println("de texto");
			printer.println("🤣😂🤣😂😊😊😁😁");
			printer.close();
			
			// Leitura
			Scanner scanner = new Scanner(f);
			while(scanner.hasNext()) {
				System.out.println(scanner.nextLine());
			}
			scanner.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}