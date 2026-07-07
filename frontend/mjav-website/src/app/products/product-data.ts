export interface RubberBandProduct {
  slug: string;
  name: string;
  shortDescription: string;
  description: string;
  colors: string[];
  sizes: string[];
  bestFor: string[];
  image: string;
}

export const rubberBandProducts: RubberBandProduct[] = [
  {
    slug: 'dc-rubber-band',
    name: 'DC Rubber Band',
    shortDescription: 'Bulk DC rubber bands for wholesale and packaging use.',
    description:
      'DC Rubber Bands are suitable for wholesalers, distributors, and packaging businesses that need reliable rubber bands in large quantities.',
    colors: ['Natural', 'Red', 'White'],
    sizes: ['Small', 'Medium', 'Large', 'Custom bulk sizes'],
    bestFor: ['Wholesale supply', 'Packaging', 'Bundling'],
    image: 'assets/images/rubber-bands-hero.png'
  },
  {
    slug: 'natural-rubber-band',
    name: 'Natural Rubber Band',
    shortDescription: 'Natural rubber bands for bulk business requirements.',
    description:
      'Natural Rubber Bands are made for large-volume buyers who need dependable stretch, strength, and consistency.',
    colors: ['Natural'],
    sizes: ['Small', 'Medium', 'Large', 'Custom bulk sizes'],
    bestFor: ['Packaging businesses', 'Distributors', 'Industrial buyers'],
    image: 'assets/images/rubber-bands-hero.png'
  },
  {
    slug: 'center-line-rubber-band',
    name: 'Center Line Rubber Band',
    shortDescription: 'Center line rubber bands for organized bundling and identification.',
    description:
      'Center Line Rubber Bands help wholesale buyers and packaging teams manage bundling, grouping, and product identification needs.',
    colors: ['Natural with center line', 'Color line options'],
    sizes: ['Medium', 'Large', 'Custom bulk sizes'],
    bestFor: ['Sorting', 'Bundling', 'Wholesale packaging'],
    image: 'assets/images/rubber-bands-hero.png'
  },
  {
    slug: 'white-rubber-band',
    name: 'White Rubber Band',
    shortDescription: 'White rubber bands for clean packaging and business use.',
    description:
      'White Rubber Bands are suitable for buyers who need a clean visual finish for packaging, grouping, and wholesale distribution.',
    colors: ['White'],
    sizes: ['Small', 'Medium', 'Large', 'Custom bulk sizes'],
    bestFor: ['Packaging', 'Wholesale distribution', 'Clean presentation'],
    image: 'assets/images/rubber-bands-hero.png'
  },
  {
    slug: 'pure-rubber-band',
    name: 'Pure Rubber Band',
    shortDescription: 'Pure rubber bands for strength and consistent stretch.',
    description:
      'Pure Rubber Bands are designed for buyers who need strong, reliable rubber bands for large-volume commercial use.',
    colors: ['Natural', 'Amber'],
    sizes: ['Small', 'Medium', 'Large', 'Custom bulk sizes'],
    bestFor: ['Industrial use', 'Packaging', 'Wholesale supply'],
    image: 'assets/images/rubber-bands-hero.png'
  },
  {
    slug: 'red-rubber-band',
    name: 'Red Rubber Band',
    shortDescription: 'Red rubber bands for color-based grouping and packaging.',
    description:
      'Red Rubber Bands are useful for wholesale buyers who need color identification, grouping, packaging, or product sorting.',
    colors: ['Red'],
    sizes: ['Small', 'Medium', 'Large', 'Custom bulk sizes'],
    bestFor: ['Sorting', 'Grouping', 'Packaging businesses'],
    image: 'assets/images/rubber-bands-hero.png'
  },
  {
    slug: 'plain-rubber-band',
    name: 'Plain Rubber Band',
    shortDescription: 'Plain rubber bands for general wholesale supply.',
    description:
      'Plain Rubber Bands are practical bulk rubber bands for distributors, wholesalers, and businesses with regular supply needs.',
    colors: ['Natural', 'Amber'],
    sizes: ['Small', 'Medium', 'Large', 'Custom bulk sizes'],
    bestFor: ['Wholesale supply', 'Bundling', 'Packaging'],
    image: 'assets/images/rubber-bands-hero.png'
  },
  {
    slug: 'silky-rubber-band',
    name: 'Silky Rubber Band',
    shortDescription: 'Silky rubber bands with a smooth finish for business use.',
    description:
      'Silky Rubber Bands provide a smoother finish for wholesale buyers who need rubber bands for packaging and presentation-focused use.',
    colors: ['Natural', 'White', 'Red'],
    sizes: ['Small', 'Medium', 'Large', 'Custom bulk sizes'],
    bestFor: ['Packaging presentation', 'Wholesale buyers', 'Bundling'],
    image: 'assets/images/rubber-bands-hero.png'
  }
];
