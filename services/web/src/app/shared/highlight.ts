export interface Segment {
  text: string;
  /** Whether the text was written as [[this]]. */
  highlight: boolean;
}

/** Splits text into plain and highlighted parts, such as "Cut prep by [[70%]]." */
export function segments(text: string): Segment[] {
  return text
    .split(/\[\[(.+?)\]\]/)
    .map((part, i) => ({ text: part, highlight: i % 2 === 1 }))
    .filter((segment) => segment.text !== '');
}
