package com.weiyun.food.recommend.conts;

public enum UserAction {
	/**用户行为对商品的评分*/
	CLICK("click", 1, "点击"),
	LIKE("like", 2, "点赞"),
	COLLECT("collect", 3, "收藏"),
	COIN("coin", 4, "投币"),
	SHARE("share", 5, "转发");

	private String action;

	private int record;

	private String desc;

	UserAction(String action, int record, String desc) {
		this.action = action;
		this.record = record;
		this.desc = desc;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public int getRecord() {
		return record;
	}

	public void setRecord(int record) {
		this.record = record;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public static int getRecord(String action) {
		for (UserAction ua : UserAction.values()) {
			if (ua.action.equals(action)) {
				return ua.record;
			}
		}
		return 0;
	}

	public static String getAction(int record) {
		for (UserAction ua : UserAction.values()) {
			if (record == ua.record) {
				return ua.action;
			}
		}
		return "";
	}
}
