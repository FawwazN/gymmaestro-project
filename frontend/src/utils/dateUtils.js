export function getDaysInWeek(weekOffset = 0) {
  const today = new Date();
  const startOfWeek = new Date(
    today.setDate(today.getDate() - today.getDay() + 1 + weekOffset * 7)
  );
  const days = [];

  for (let i = 0; i < 7; i++) {
    const next = new Date(startOfWeek);
    next.setDate(startOfWeek.getDate() + i);
    days.push(next.toLocaleDateString("en-US", { weekday: "long" }));
  }

  return days;
}
