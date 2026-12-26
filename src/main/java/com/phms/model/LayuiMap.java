package com.phms.model;

import java.util.HashMap;

/**
 * class name: LayuiMap返回模型 <BR>
 * class description: please write your description <BR>
 */
public class LayuiMap extends HashMap<String, Object> {

	/**
	 * define a field serialVersionUID which type is long
	 */
	private static final long serialVersionUID = 1L;


	public LayuiMap success() {
		this.put("code", 0);
		this.put("src", "");
		return this;
	}

	public LayuiMap fail() {
		this.put("code", -1);
		return this;
	}

	public LayuiMap message(Object message) {
		this.put("message", message);
		return this;
	}

	/**
	 * 返回数据
	 */
	public LayuiMap data(Object message) {
		this.put("data", message);
		return this;
	}

}
