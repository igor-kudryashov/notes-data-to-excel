package com.github.ik.notes.export;

import com.github.ik.notes.export.models.Configuration;
import com.github.ik.notes.export.models.Field;
import com.github.ik.notes.export.models.Key;
import lotus.domino.DateRange;
import lotus.domino.DateTime;
import lotus.domino.NotesException;
import lotus.domino.Session;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.transform.stream.StreamSource;
import java.io.File;
import java.io.StringReader;
import java.util.Collections;
import java.util.List;
import java.util.Vector;

/**
  * ConfigurationReader is responsible for reading the configuration from a file or a string.
  * It provides methods for getting various configuration parameters such as server name, database file name,
  * output file name, view name, search expression, and fields to export.
  *
  * @author Igor Kudryashov
  */
public class ConfigurationReader {

	Configuration config;
	Session session;

	/**
	  * Constructs a new ConfigurationReader for the specified session and file.
	  *
	  * @param session The session to use for creating DateTimes and DateRanges
	  * @param file The file to read the configuration from
	  */
	public ConfigurationReader(Session session, File file) {
		this.session = session;
        if (file != null && file.exists()) {
            try {
                JAXBContext jaxbContext = JAXBContext.newInstance(Configuration.class);
                Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                config = (Configuration) unmarshaller.unmarshal(file);
            } catch (JAXBException e) {
                e.printStackTrace();
            }
        }
	}

	/**
	  * Constructs a new ConfigurationReader for the specified session and string.
	  *
	  * @param session The session to use for creating DateTimes and DateRanges
	  * @param source The string to read the configuration from
	  */
	public ConfigurationReader(Session session, String source) {
		this.session = session;
        if (source != null && !source.isEmpty()) {
            try {
                JAXBContext jaxbContext = JAXBContext.newInstance(Configuration.class);
                Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                config = (Configuration) unmarshaller.unmarshal(new StreamSource(new StringReader(source)));
            } catch (JAXBException e) {
                e.printStackTrace();
            }
        }
	}

	/**
	  * Gets the server name from the configuration.
	  *
	  * @return The server name
	  */
	public String getServer() {
		return config.getServer();
	}

	/**
	  * Gets the database file name from the configuration.
	  *
	  * @return The database file name
	  */
	public String getFilename() {
		return config.getFilename();
	}

	/**
	  * Gets the output file name from the configuration.
	  *
	  * @return The output file name
	  */
	public String getOutput() {
        try {
            FileNameFormatter.validate(config.getOutput());
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
             // Conclusion: The date format within  {date:} is not specified. An example of a correct format is:  {date:ddMMyyyyHHmmss}
        }
        return FileNameFormatter.format(config.getOutput());
	}

	/**
	  * Gets the view name from the configuration.
	  *
	  * @return The view name
	  */
	public String getView() {
		return config.getView();
	}

	/**
	  * Gets the key from the configuration.
	  *
	  * @return The key as a Vector
	  * @throws NotesException If an error occurs while creating DateTimes and DateRanges
	  */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Vector getKey() throws NotesException {
		Vector v = new Vector();
		List<Key> keyList = config.getKeys();
		if (keyList != null && !keyList.isEmpty()) {
			Collections.sort(keyList);
			for (Key key : keyList) {
				if ("Integer".equals(key.getType())) {
					v.add(new Integer(Integer.parseInt(key.getValue())));
				}
				if ("Double".equals(key.getType())) {
					v.add(new Double(Double.parseDouble(key.getValue())));
				}
				if ("DateTime".equals(key.getType())) {
					DateTime dt = session.createDateTime(key.getValue());
					v.add(dt);
				}
				if ("DateRange".equals(key.getType())) {
					DateRange dateRange = session.createDateRange();
					dateRange.setText(key.getValue());
					v.add(dateRange);
				}
				if ("String".equals(key.getType())) {
				    v.add(key.getValue().trim());
				}
			}
		}
		return v;
	}

	/**
	  * Gets the search expression from the configuration.
	  *
	  * @return The search expression
	  */
	public String getSearch() {
		return config.getSearch();
	}

	/**
	  * Gets the fields to export from the configuration.
	  *
	  * @return The list of fields to export
	  */
	public List<Field> getFields() {
		List<Field> fields = config.getFields();
		Collections.sort(fields);
		return fields;
	}

}
