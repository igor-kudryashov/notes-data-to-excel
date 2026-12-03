package com.github.ik.notes.export;

import com.github.ik.notes.export.models.Field;
import com.github.ik.utils.StringUtils;
import com.github.ik.utils.excel.ExcelWriter;
import lotus.domino.*;
import org.apache.commons.cli.*;
// import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Sheet;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Vector;

/**
 * The main class for exporting data from a Lotus Notes database to an Excel file.
 */
public class Export extends NotesThread {

    private static String filename = "config.xml";
    private Session session = null;
    private int lastPercent;
    private int count = 0;
    private ExcelWriter writer;
    private Sheet sheet;
    private static boolean isSilent = false;

    /**
     * Main method for running the Export class.
     *
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        try {
            // create Options object
            Options options = new Options();

            // add options
            options.addOption("c", "config", true, "configuration file");
            options.addOption("s", "silent", false, "silent mode");
            options.addOption("h", "help", false, "Show help");

            CommandLineParser parser = new DefaultParser();
            CommandLine cmd = parser.parse(options, args);
            cmd = parser.parse(options, args);

            HelpFormatter formatter = new HelpFormatter();
            if (cmd.hasOption("h")) {
                formatter.printHelp(Export.class.getSimpleName() + " [options]", options);
                System.exit(0);
            }

            if (!cmd.hasOption("c")) {
                System.err.println("Configuration file is required! Use -c <file>");
                formatter.printHelp(Export.class.getSimpleName(), options);
                System.exit(1);
            }
            if (cmd.hasOption("c")) {
                filename = cmd.getOptionValue("c");
                File file = new File(filename);
                if (!file.exists()) {
                    System.err.println("The configuration file '" + filename + "' not found.%n");
                    System.exit(1);
                }
            }
            isSilent = cmd.hasOption("s");
            new Export().start();
        } catch (ParseException e) {
            System.err.println("Error parsing command line: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Starts the Notes application and performs the export process.
     */
    public void runNotes() {
        try {
            session = NotesFactory.createSession();
            if (!isSilent) {
                System.out.printf("Read the settings from a file <%s>.%n", filename);
            }
            ConfigurationReader config = new ConfigurationReader(session, new File(filename));
            List<Field> fieldsList = config.getFields();
            ArrayList<String> fields = new ArrayList<>();
            ArrayList<String> headers = new ArrayList<>();
            for (Field field : fieldsList) {
                headers.add(field.getTitle());
                fields.add(field.getValue());
            }
            writer = new ExcelWriter();
            sheet = writer.createSheet("Sheet1");
            writer.createRow(sheet, headers.toArray(), null);
            if (StringUtils.isBlank(config.getSearch()) && StringUtils.isBlank(config.getView())) {
                if (!isSilent) {
                    System.out.println("Source for documents search is not set.");
                }
            } else {
                Database database = session.getDatabase(config.getServer(), config.getFilename());
                if (database.isOpen()) {
                    if (!isSilent) {
                        System.out.printf("Use a database <%s> on the server <%s>%n", database.getFilePath(),
                                config.getServer());
                    }
                    if (StringUtils.isNotBlank(config.getView())) {
                        View view = database.getView(config.getView());
                        view.refresh();
                        @SuppressWarnings("rawtypes")
                        Vector key = config.getKey();
                        if (key == null || key.isEmpty()) {
                            if (!isSilent) {
                                System.out.printf("Search documents by view <%s>...%n", view.getName());
                            }
                            processByView(view, fields);
                        } else {
                            if (!isSilent) {
                                System.out.printf("Search documents by view <%s> with key <%s>...%n", view.getName(),
                                        key.toString());
                            }
                            DocumentCollection dc = view.getAllDocumentsByKey(key, true);
                            processByCollection(dc, fields);
                            dc.recycle();
                        }
                        view.recycle();
                    } else if (StringUtils.isNotBlank(config.getSearch())) {
                        if (!isSilent) {
                            System.out.printf("Search documents by formula <%s>...%n", config.getSearch());
                        }
                        DocumentCollection dc = database.search(config.getSearch(), null, 0);
                        processByCollection(dc, fields);
                        dc.recycle();
                    }
                    database.recycle();
                    if (count > 0) {
                        if (!isSilent) {
                            System.out.println("Processing of file Microsoft Excel...");
                        }
                        // format first worksheet
                        writer.setAutoSizeColumns(sheet, true);
                        File file = new File(config.getOutput());
                        writer.saveToFile(file.getAbsolutePath());
                        if (Desktop.isDesktopSupported()) {
                            try {
                                Desktop desktop = Desktop.getDesktop();
                                desktop.open(file);
                            } catch (IOException e) {
                                System.err.println("Could not open file with desktop: " + e.getMessage());
                            }
                        }
                        System.out.println("Done.");
                    }
                } else {
                    System.err.println("Can't open the database '" + config.getFilename() + "' on server '" + config.getServer() + "'.");
                    System.exit(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (session != null)
                    session.recycle();
            } catch (NotesException e) {
                System.err.println("Could not recycle session: " + e.id + ". " + e.text);
            }
        }
    }

    /**
     * Processes documents by view.
     *
     * @param view    The view to process documents from
     * @param fields  The list of fields to export
     * @throws NotesException If an error occurs during the processing
     */
    void processByView(View view, ArrayList<String> fields) throws NotesException {
        view.setAutoUpdate(false);
        ViewEntryCollection vc = view.getAllEntries();
        count = vc.getCount();
        if (count > 0) {
            int counter = 0;
            if (!isSilent) {
                System.out.printf("Found %d documents%n", count);
            }
            Document document = view.getFirstDocument();
            Document temp = null;
            if (!isSilent) {
                System.out.println("Processing...");
            }
            while (document != null) {
                if (!isSilent) {
                    updatePercentageBar(getPercentValue(++counter, count));
                }
                temp = view.getNextDocument(document);
                processDocument(document, fields);
                document.recycle();
                document = temp;
            }
        }
        view.recycle();
    }

    /**
     * Processes a single document.
     *
     * @param document The document to process
     * @param fields   The list of fields to export
     * @throws NotesException If an error occurs during the processing
     */
    @SuppressWarnings("unchecked")
    private void processDocument(Document document, ArrayList<String> fields) throws NotesException {
        List<Object> values = new ArrayList<>();
        for (String field : fields) {
            @SuppressWarnings("rawtypes")
            Vector<String> v = new Vector<>();
            try {
                if (StringUtils.isBlank(field)) {
                    v.add("");
                } else {
                    v = session.evaluate(field, document);
                }
            } catch (NotesException e) {
                if (e.id == NotesError.NOTES_ERR_INVALID_FORMULA) {
                    System.err.println("Invalid formula: " + field);
                    System.exit(1);
                } else if (e.id == NotesError.NOTES_ERR_FORMEVAL_FAILED) {
                    v.add("#VALUE!");
                    throw new RuntimeException("Could not evaluate formula: '" + field + "'.", e);
                } else {
                    throw new NotesException(e.id, e.text, e);
                }
            }
            if (v.size() > 1) {
                ArrayList<Object> value = new ArrayList<>();
                for (Object o : v) {
                    if (o != null) {
                        if (o.getClass().getName().contains("DateTime")) {
                            value.add(getDate(o));
                        } else {
                            value.add(o);
                        }
                    } else {
                        value.add("");
                    }
                }
                values.add(value);
            } else {
                Object o = v.get(0);
                if (o.getClass().getName().contains("DateTime")) {
                    values.add(getDate(o));
                } else {
                    values.add(o);
                }
            }
        }
        writer.createRow(sheet, values.toArray(), null);
    }

    /**
     * Extracts the date from a Notes DateTime object.
     *
     * @param o The object to extract the date from
     * @return The date as a Date object, or null if not a DateTime object
     * @throws NotesException If an error occurs during the extraction
     */
    private Date getDate(Object o) throws NotesException {
        if (o.getClass().getName().contains("DateTime")) {
            String dateOnly = ((DateTime) o).getDateOnly();
            if (StringUtils.isNotBlank(dateOnly)) {
                return ((DateTime) o).toJavaDate();
            } else {
                return null;
            }
        }
        return null;
    }

    /**
     * Processes documents by collection.
     *
     * @param dc     The document collection to process documents from
     * @param fields The list of fields to export
     * @throws NotesException If an error occurs during the processing
     */
    void processByCollection(DocumentCollection dc, ArrayList<String> fields) throws NotesException {
        Document temp = null;
        Document document = dc.getFirstDocument();
        count = dc.getCount();
        if (!isSilent) {
            System.out.printf("Found %d documents%n", count);
        }
        if (count > 0) {
            int counter = 0;
            if (!isSilent) {
                System.out.println("Processing...");
            }
            while (document != null) {
                if (!isSilent) {
                    updatePercentageBar(getPercentValue(++counter, count));
                }
                temp = dc.getNextDocument(document);
                processDocument(document, fields);
                document.recycle();
                document = temp;
            }
        }
    }

    /**
     * Updates the progress bar with the current percentage.
     *
     * @param progress The current progress percentage
     */
    void updatePercentageBar(float progress) {
        int percent = (int) Math.round(progress);
        if (Math.abs(percent - lastPercent) >= 1) {
            StringBuilder template = new StringBuilder("\r[");
            for (int i = 0; i < 50; i++) {
                if (i < percent * .5) {
                    template.append("=");
                } else if (i == percent * .5) {
                    template.append(">");
                } else {
                    template.append(" ");
                }
            }
            template.append("] %s   ");
            if (percent >= 100) {
                template.append("%n");
            }
            if (!isSilent) {
                System.out.printf(template.toString(), percent + "%");
            }
            lastPercent = percent;
        }
    }

    /**
     * Calculates the percentage value based on the current and total values.
     *
     * @param current The current value
     * @param total   The total value
     * @return The percentage value
     */
    int getPercentValue(int current, int total) {
        return (int) (current * 100.0f / total);
    }
}