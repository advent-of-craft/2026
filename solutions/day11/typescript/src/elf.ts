export interface Elf {
  readonly id: string;
  readonly name: string;
  readonly baseRate: number;
  readonly loggedHours: number;
  readonly restHours: number;
  readonly worksNights: boolean;
  readonly onCall: boolean;
}
