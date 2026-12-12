import type { Week } from "./week";

export interface Pay {
  readonly elfId: string;
  readonly week: Week;
  readonly amount: number;
  readonly kind: string;
}
