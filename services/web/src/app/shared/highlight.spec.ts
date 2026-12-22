import { segments } from './highlight';

describe('segments', () => {
  it('splits out the highlighted parts', () => {
    expect(segments('Cut prep by [[about 70%]] across [[4]] processors.')).toEqual([
      { text: 'Cut prep by ', highlight: false },
      { text: 'about 70%', highlight: true },
      { text: ' across ', highlight: false },
      { text: '4', highlight: true },
      { text: ' processors.', highlight: false },
    ]);
  });

  it('leaves text without markers alone', () => {
    expect(segments('Plain text.')).toEqual([{ text: 'Plain text.', highlight: false }]);
  });

  it('handles a highlight at the very start or end', () => {
    expect(segments('[[First]] and [[last]]')).toEqual([
      { text: 'First', highlight: true },
      { text: ' and ', highlight: false },
      { text: 'last', highlight: true },
    ]);
  });
});
