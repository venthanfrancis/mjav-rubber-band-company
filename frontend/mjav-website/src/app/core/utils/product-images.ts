const PRODUCT_IMAGE_BY_SLUG: Record<string, string> = {
    'dc-rubber-band': '/assets/images/dc-rubber-band.jpg',
    'natural-rubber-band': '/assets/images/natural-rubber-band.jpg',
    'center-line-rubber-band': '/assets/images/center-line-rubber-band.jpg',
    'white-rubber-band': '/assets/images/white-rubber-band.jpg',
    'pure-rubber-band': '/assets/images/pure-rubber-band.jpg',
    'red-rubber-band': '/assets/images/red-rubber-band.jpg',
    'silky-rubber-band': '/assets/images/silky-rubber-band.jpg'
};

export function getProductImage(slug: string, fallbackUrl: string): string {
    return PRODUCT_IMAGE_BY_SLUG[slug] ?? fallbackUrl;
}
