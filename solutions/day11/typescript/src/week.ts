const DAY_MS = 24 * 60 * 60 * 1000;

export class Week {
  constructor(readonly start: Date) {}

  static starting(year: number, month: number, day: number): Week {
    return new Week(new Date(Date.UTC(year, month - 1, day)));
  }

  includes(day: Date): boolean {
    return day.getTime() >= this.start.getTime() && day.getTime() < this.start.getTime() + 7 * DAY_MS;
  }

  hasChristmasEve(): boolean {
    return this.includes(new Date(Date.UTC(this.start.getUTCFullYear(), 11, 24)));
  }

  toString(): string {
    return `week of ${this.start.toISOString().slice(0, 10)}`;
  }
}
