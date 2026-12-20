package vn.mapha.fx;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.IntConsumer;
import vn.mapha.MaphaMod;

/** Bộ lập lịch chạy mỗi server tick: mọi đạn / hiệu ứng / animation đều là Task. */
public final class Tasks {
	private Tasks() {}

	public abstract static class Task {
		public int age;
		private boolean done;

		protected abstract void tick();

		/** Dọn dẹp (xoá display, trả block...). Luôn được gọi đúng một lần. */
		protected void end() {}

		public void finish() { done = true; }
		public boolean isDone() { return done; }
	}

	private static final List<Task> ACTIVE = new ArrayList<>();
	private static final List<Task> PENDING = new ArrayList<>();

	public static void add(Task t) {
		PENDING.add(t);
	}

	public static void tick() {
		if (!PENDING.isEmpty()) {
			ACTIVE.addAll(PENDING);
			PENDING.clear();
		}
		Iterator<Task> it = ACTIVE.iterator();
		while (it.hasNext()) {
			Task t = it.next();
			t.age++;
			try {
				if (!t.done) t.tick();
			} catch (Throwable e) {
				MaphaMod.LOGGER.error("Task lỗi", e);
				t.done = true;
			}
			if (t.done) {
				try {
					t.end();
				} catch (Throwable e) {
					MaphaMod.LOGGER.error("Task end lỗi", e);
				}
				it.remove();
			}
		}
	}

	/** Gọi khi tắt server để trả lại block tạm / xoá display. */
	public static void clearAll() {
		ACTIVE.addAll(PENDING);
		PENDING.clear();
		for (Task t : ACTIVE) {
			try {
				t.end();
			} catch (Throwable ignored) {
			}
		}
		ACTIVE.clear();
	}

	public static void after(int ticks, Runnable r) {
		add(new Task() {
			@Override protected void tick() {
				if (age >= ticks) {
					r.run();
					finish();
				}
			}
		});
	}

	/** Chạy r mỗi `period` tick trong `duration` tick; tham số = số lần đã chạy. */
	public static void every(int period, int duration, IntConsumer r) {
		add(new Task() {
			int n;
			@Override protected void tick() {
				if (age % period == 0) r.accept(n++);
				if (age >= duration) finish();
			}
		});
	}
}
