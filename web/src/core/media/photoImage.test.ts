/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {describe, expect, it} from 'vitest';
import {fitWithin, PHOTO_MAX_SIDE} from './photoImage';

describe('fitWithin', () => {
	it('keeps an image that is already within the limit at its original size', () => {
		expect(fitWithin(800, 600, PHOTO_MAX_SIDE)).toEqual({width: 800, height: 600});
	});

	it('keeps an image whose longest side is exactly the limit', () => {
		expect(fitWithin(1024, 768, PHOTO_MAX_SIDE)).toEqual({width: 1024, height: 768});
	});

	it('shrinks a landscape image so its width is the limit, keeping the proportion', () => {
		expect(fitWithin(4000, 3000, PHOTO_MAX_SIDE)).toEqual({width: 1024, height: 768});
	});

	it('shrinks a portrait image so its height is the limit, keeping the proportion', () => {
		expect(fitWithin(3024, 4032, PHOTO_MAX_SIDE)).toEqual({width: 768, height: 1024});
	});

	it('never rounds a very thin side down to zero', () => {
		expect(fitWithin(5000, 2, PHOTO_MAX_SIDE)).toEqual({width: 1024, height: 1});
	});
});
