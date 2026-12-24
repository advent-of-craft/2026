import type { Toy } from "./catalog.ts";
import { key } from "./names.ts";
import type { Child } from "./register.ts";
import { canBuild, type Workshop } from "./workshops.ts";

const BUDGET = 40;
const SIGNATURE_THRESHOLD = 30;

export class Slip {
  readonly child: Child;
  readonly toy: Toy;
  readonly workshop: Workshop;

  constructor(child: Child, toy: Toy, workshop: Workshop) {
    this.child = child;
    this.toy = toy;
    this.workshop = workshop;
  }

  get key(): string {
    return key(this.child.name, this.child.town);
  }

  get needsASignature(): boolean {
    return this.toy.price > SIGNATURE_THRESHOLD;
  }

  refusal(): string | undefined {
    return (
      this.naughtyGetsOnlyCoal() ??
      this.niceNeverGetsCoal() ??
      this.withinBudget() ??
      this.oldEnough() ??
      this.workshopBuildsIt() ??
      this.workshopHasAFreeSlot()
    );
  }

  private naughtyGetsOnlyCoal(): string | undefined {
    return this.child.status === "naughty" && this.toy.name !== "coal"
      ? `the Register says ${this.child.name} is naughty: coal, no discussion.`
      : undefined;
  }

  private niceNeverGetsCoal(): string | undefined {
    return this.child.status !== "naughty" && this.toy.name === "coal"
      ? `the Register says ${this.child.name} is nice: coal is for naughty children only.`
      : undefined;
  }

  private withinBudget(): string | undefined {
    return this.toy.price > BUDGET
      ? `${this.toy.name} costs ${this.toy.price} snow-coins, over the ${BUDGET} snow-coin budget.`
      : undefined;
  }

  private oldEnough(): string | undefined {
    return this.child.age < this.toy.fromAge
      ? `${this.toy.name} is from age ${this.toy.fromAge}, the Register says ${this.child.name} is ${this.child.age}.`
      : undefined;
  }

  private workshopBuildsIt(): string | undefined {
    return canBuild(this.workshop, this.toy.name) ? undefined : `${this.workshop.name} does not build ${this.toy.name}.`;
  }

  private workshopHasAFreeSlot(): string | undefined {
    return this.workshop.freeSlots === 0 ? `${this.workshop.name} has no free slot.` : undefined;
  }
}
