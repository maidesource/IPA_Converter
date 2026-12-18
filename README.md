IPA Converter: A Java-based, rule-driven International Phonetic Alphabet (IPA) converter supporting English, German, and Turkish.

1. Project Overview
   IPA Converter is a console-based Java application that converts written text into its International Phonetic Alphabet (IPA) representation.
   The application uses language-specific pronunciation mappings and phonetic conversion rules to generate IPA transcriptions. It currently supports three languages: English, German, and Turkish.
   The project follows a data-driven architecture, allowing new languages to be added through external data files without requiring changes to the core conversion engine.
   This project was developed as part of a Java Object-Oriented Programming assignment to demonstrate practical Java development, structured programming, file handling, and extensible software design.

2. Features
   +Multilingual Support: Supports English, German, and Turkish.
   +IPA Transcription: Converts written words into their phonetic representations.
   +Rule-Based Conversion: Applies language-specific pronunciation rules.
   +Regular Expressions: Uses Java Regex to process pronunciation patterns.
   +CSV Data Processing: Loads phonetic mappings from external CSV files.
   +TXT Rule Processing: Loads language-specific pronunciation rules from text files.
   +Language Switching: Allows users to change the active language during interactive sessions.
   +Input Validation: Checks whether input characters are supported by the selected language.
   +Two Operating Modes:
      Interactive console mode.
      Command-line argument mode.
   +UTF-8 Support: Handles language-specific characters and special letters.

3. Technologies Used
   +Programming Language: Java
   +Development Environment: IntelliJ IDEA
   +Java Collections Framework: HashMap, ArrayList, LinkedHashMap
   +Regular Expressions: Pattern and Matcher
   +File Handling: Java NIO
   +Data Formats: CSV and TXT

4. Supported Languages
   +English: 'en', (eng.csv, eng.txt)
   +German: 'de', (deu.csv, deu.txt)
   +Turkish: 'tr' (tur.txt)

5. Project Structure

IPA_Converter/
│
├── src/
│   └── RuleIpaConverter.java
│
├── eng.csv
├── eng.txt
├── deu.csv
├── deu.txt
├── tur.csv
├── .gitignore
└── README.md

6. How It Works
   The application follows a rule-based phonetic conversion process:
   Loads language-specific pronunciation rules from TXT files.
   Loads phonetic mappings from CSV files.
   Processes the input according to the selected language.
   Applies pronunciation rules using regular expressions.
   Matches character sequences with their corresponding IPA representations.
   Generates the final phonetic transcription.
   The conversion algorithm uses the longest matching sequence available in the phonetic mapping table to improve transcription accuracy.

7. Object-Oriented Programming and Design Principles
   The project uses structured Java design and applies selected Object-Oriented Programming principles.
   
Encapsulation
The application uses private nested classes, such as Rule and Language, to organize related data and restrict direct access to internal implementation details. Private methods also help control access to internal operations.

Abstraction
Complex operations are separated into dedicated methods, such as loadRules(), loadTable(), and convertWord(). This separates implementation details from the overall conversion process and improves code organization.

Open/Closed Principle (OCP)
The application follows the idea of being open for extension but closed for modification. New languages can be supported by adding language-specific CSV and TXT data files without requiring separate Java classes or changes to the core conversion engine, provided the required file format and language configuration are followed.

Extensibility
The data-driven architecture makes the application easier to extend and maintain. Instead of implementing separate conversion classes for every language, the application uses a shared conversion engine with external language-specific data.

Design Decision: Inheritance and runtime polymorphism were not necessary for the current implementation because language-specific pronunciation behavior is handled through external configuration files rather than separate language-specific subclasses.

8. Installation and Setup
Requirements
   +Java Development Kit (JDK)
   +IntelliJ IDEA or another Java-compatible IDE

Installation Steps

+Clone the repository: git clone https://github.com/maidesource/IPA_Converter.git
+Open the project in IntelliJ IDEA.
+Make sure all CSV and TXT data files are located in the project's working directory.
+Locate RuleIpaConverter.java inside the src folder.
+Run the application using the main() method.

9. How To Use
+Interactive Console Mode
Run the application without command-line arguments.
The default language is Turkish (tr).
Enter en to switch to English.
Enter de to switch to German.
Enter tr to switch to Turkish.
Enter a word or sentence to receive its IPA transcription.
Enter q or quit to exit the application.
+Command-Line Argument Mode
The application also supports direct conversion through command-line arguments.
Example:
java RuleIpaConverter en hello
The application processes the input using the selected language and displays the corresponding IPA transcription.
Supported language codes: en, de, and tr.

10. Error Handling and Validation
The application includes basic validation and error handling mechanisms:
+Detects missing language data files.
+Checks whether input characters belong to the selected language's supported alphabet.
+Handles UTF-8 encoded language data.
+Provides error messages for invalid language selections and missing data files.

11. Future Improvements
    Adding support for more languages.
    Developing a graphical user interface (GUI).
    Improving pronunciation rule coverage and transcription accuracy.
    Adding automated unit tests.
    Integrating a database for language and pronunciation data management.

12. Author
    Maide Oskay

13. Repository
    IPA_Converter – GitHub Repository
