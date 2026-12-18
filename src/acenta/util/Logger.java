package acenta.util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    
    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String LOG_FILE = "rotago.log";

    public static void log(String message) {
        String logMessage = "[" + dtf.format(LocalDateTime.now()) + "] " + message;
        
   
        try {
            PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
            out.println(logMessage);
        } catch (Exception e) {
            System.out.println(logMessage); 
        }
        
     
        try (FileWriter fw = new FileWriter(LOG_FILE, StandardCharsets.UTF_8, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter pw = new PrintWriter(bw)) {
            pw.println(logMessage);
        } catch (IOException e) {
            System.err.println("Log yazma hatası: " + e.getMessage());
        }
    }
}