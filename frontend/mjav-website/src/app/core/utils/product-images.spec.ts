import { getProductImage } from './product-images';

describe('getProductImage', () => {
  it('returns the mapped photo for a known slug', () => {
    expect(getProductImage('dc-rubber-band', '/assets/images/rubber-bands-hero.png'))
      .toBe('/assets/images/dc-rubber-band.jpg');
  });

  it('returns the mapped photo for every currently supported slug', () => {
    const slugs = [
      'dc-rubber-band',
      'natural-rubber-band',
      'center-line-rubber-band',
      'white-rubber-band',
      'pure-rubber-band',
      'red-rubber-band',
      'silky-rubber-band'
    ];

    slugs.forEach((slug) => {
      const result = getProductImage(slug, '/assets/images/rubber-bands-hero.png');
      expect(result).not.toBe('/assets/images/rubber-bands-hero.png');
      expect(result).toContain(slug);
    });
  });

  it('falls back to the provided URL for an unmapped slug', () => {
    expect(getProductImage('plain-rubber-band', '/assets/images/rubber-bands-hero.png'))
      .toBe('/assets/images/rubber-bands-hero.png');
  });

  it('falls back to the provided URL for an unrecognized slug', () => {
    expect(getProductImage('does-not-exist', '/fallback.jpg')).toBe('/fallback.jpg');
  });
});
