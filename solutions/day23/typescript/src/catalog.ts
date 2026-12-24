import { rows } from "./csv.ts";
import { same } from "./names.ts";
import type { Print } from "./output.ts";

export type Toy = {
  name: string;
  price: number;
  fromAge: number;
};

export class Catalog {
  private readonly toys: Toy[];

  private constructor(toys: Toy[]) {
    this.toys = toys;
  }

  static load(file: string): Catalog {
    return new Catalog(rows(file).map(([name, price, fromAge]) => ({ name, price: Number(price), fromAge: Number(fromAge) })));
  }

  find(name: string): Toy | undefined {
    return this.toys.find((toy) => same(toy.name, name));
  }

  canonical(name: string): string {
    return this.find(name)?.name ?? name.trim().toLowerCase();
  }

  print(out: Print): number {
    out(`${"toy".padEnd(16)} ${"price".padStart(6)}  from age`);
    for (const toy of this.toys) {
      out(`${toy.name.padEnd(16)} ${String(toy.price).padStart(6)}  ${toy.fromAge}`);
    }
    return 0;
  }
}
