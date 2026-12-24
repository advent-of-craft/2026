export function normalize(text: string): string {
  return text
    .normalize("NFD")
    .replace(/\p{M}/gu, "")
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-|-$/g, "");
}

export function same(a: string, b: string): boolean {
  return normalize(a) === normalize(b);
}

export function key(child: string, town: string): string {
  return normalize(`${child} ${town}`);
}
