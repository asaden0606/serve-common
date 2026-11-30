package net.funbari.common.utils;

import java.util.ArrayList;
import java.util.List;

public class MathUtils {

	public static Float increase(Float inCurrent, Float inOld)
			 {
		if (inCurrent == null || inOld == null || inOld == 0.0f) {
			return null;
		}

		if (inCurrent < 0 && inOld < 0) {
			return 0.0f;
		}

		float res = (inCurrent - inOld) / (float) inOld;
		return Float.isFinite(res) ? res : null;
	}

	public static Float multiply(Float a, Float b) {
		if (a == null || b == null) {
			return null;
		}

		return a * b;
	}

	public static Integer multiply(Integer a, Integer b) {
		if (a == null || b == null) {
			return null;
		}

		return a * b;
	}

	public static Float devide(Float a, Float b) {
		if (a == null || b == null || b == 0.0) {
			return null;
		}

		return a / b;
	}

	public static Double add(Double a, Double b) {
		if (a == null || b == null) {
			return null;
		}

		return a + b;
	}

	public static Long add(Long a, Long b) {
		if (a == null || b == null) {
			return null;
		}

		return a + b;
	}

	public static Integer add(Integer a, Integer b) {
		if (a == null || b == null) {
			return null;
		}

		return a + b;
	}

	public static Float add(Float a, Float b) {
		if (a == null || b == null) {
			return null;
		}

		return a + b;
	}

	public static Float calcKairi(Float current, Float avg) {
		if (current == null || avg == null) {
			return null;
		}
		if (avg == 0) {
			return null;
		}

		return (current - avg) / avg;
	}

	public static <T> List<List<T>> powerset(List<T> set) {
		return powerset(set, 0, set.size());
	}

	public static <T> List<List<T>> powerset(List<T> set, int minSize, int inMaxSize) {
		var powerset = new ArrayList<List<T>>();

		for (var i = 0; i < Math.pow(2, set.size()); i++) {
			var subset = new ArrayList<T>();

			int n = i;

			for (int j = 0; 0 < n; j++, n >>= 1) {
				if ((n & 1) == 1) {
					subset.add(set.get(j));
				}
			}

			if (minSize <= subset.size() && subset.size() <= inMaxSize) {
				powerset.add(subset);
			}
		}

		return powerset;
	}

}
