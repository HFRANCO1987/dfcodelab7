package br.com.dfcodelab.lang.interpreter;

public interface IOHandler {
    void write(String text);
    void writeln(String text);
    String read(String prompt);
    void clear();
}
