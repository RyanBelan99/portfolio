export interface Segment {
  text: string;
  /** True for the parts written as [[this]]: the results a reader should see first. */
  highlight: boolean;
}

/**
 * Splits "Cut test prep by [[about 70%]]." into plain and highlighted parts, so content can mark
 * its key results inline without any HTML in the data.
 */
export function segments(text: string): Segment[] {
  return text
    .split(/\[\[(.+?)\]\]/)
    .map((part, i) => ({ text: part, highlight: i % 2 === 1 }))
    .filter((segment) => segment.text !== '');
}
