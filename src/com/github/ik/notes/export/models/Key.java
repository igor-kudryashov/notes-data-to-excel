package com.github.ik.notes.export.models;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * Created by Igor Kudryashov on 01.09.2016.
 */

public class Key implements Comparable<Key>{
    private int position = 0;
    private String type;
    private String value;
    
	@Override
	public int compareTo(Key o) {
		return position - o.getPosition();
	}

	public int getPosition() {
		return position;
	}

	@XmlAttribute(required = false)
	public void setPosition(int position) {
		this.position = position;
	}

	public String getType() {
		return type;
	}

	@XmlElement
	public void setType(String type) {
		this.type = type;
	}

	public String getValue() {
		return value;
	}

	@XmlElement
	public void setValue(String value) {
		this.value = value;
	}

}
