package com.github.ik.notes.export.models;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * Created by Igor Kudryashov on 01.09.2016.
 */
@XmlRootElement
public class Configuration {
	private String server;
	private String filename;
	private String view;
	private String search;
	private String output;
	private List<Field> fields;
	private List<Key> keys;

	
	public String getServer() {
		return server;
	}

	@XmlElement
	public void setServer(String server) {
		this.server = server;
	}

	public String getFilename() {
		return filename;
	}

	@XmlElement
	public void setFilename(String filename) {
		this.filename = filename;
	}

	public String getOutput(){
		return output;
	}

	@XmlElement
	public void setOutput(String output){
		this.output = output;
	}

	public String getView() {
		return view;
	}

	@XmlElement
	public void setView(String view) {
		this.view = view;
	}

	public String getSearch() {
		return search;
	}

	@XmlElement
	public void setSearch(String search) {
		this.search = search;
	}

	public List<Field> getFields() {
		return fields;
	}

	@XmlElementWrapper(name = "fields")
	@XmlElement(name = "field")
	public void setFields(List<Field> fields) {
		this.fields = fields;
	}

	public List<Key> getKeys() {
		return keys;
	}

	@XmlElementWrapper(name = "keys")
	@XmlElement(name = "key")
	public void setKeys(List<Key> keys) {
		this.keys = keys;
	}
}
