package nycu.tools;

import java.time.Instant;

public class instantMaker {
	public static Instant getNowInstant() {
		return Instant.now();
	}
	
	public static long getNowLong() {
		return getLongFromInstant(getNowInstant());
	}
	
	public static Instant getInstantFromDigits(int year, int month, int date, int hour, int minute, int second) {
		String isoString = Integer.toString(year) + "-" + Integer.toString(month) + "-" + Integer.toString(date) +
						"T" + Integer.toString(hour) + ":" + Integer.toString(minute) + ":" + Integer.toString(second) + ".00Z";
		return getInstantFromIsoString(isoString);
	}
	
	public static long getLongFromDigits(int year, int month, int date, int hour, int minute, int second) {
		return getInstantFromDigits(year, month, date, hour, minute, second).toEpochMilli();
	}
	
	public static Instant getInstantFromIsoString(String isoDateString) {
		return Instant.parse(isoDateString);
	}
	
	public static long getLongFromIsoString(String isoDateString) {
		return getInstantFromIsoString(isoDateString).toEpochMilli();
	}
	
	public static Instant getInstantFromLong(long timestamp) {
		return Instant.ofEpochMilli(timestamp);
		
	}
	
	public static long getLongFromInstant(Instant thisInstant) {
		return thisInstant.toEpochMilli();
	}
}
