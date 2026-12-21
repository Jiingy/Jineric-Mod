package jingy.jineric.base.injected_interfaces;

public interface JmCampfireBlockEntity {
	
	default void jineric$setCookingTime(int index, int cookingTimes) {
		throw new RuntimeException("Failed to apply!");
	}
	
	default void jineric$setCookingTotalTime(int index, int cookingTotalTimes) {
		throw new RuntimeException("Failed to apply!");
	}
}
