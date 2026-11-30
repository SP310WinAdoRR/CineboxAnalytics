const assert = require('node:assert/strict');
const { randomUUID } = require('node:crypto');
const { chromium } = require('playwright');

(async () => {
    const browser = await chromium.launch();
    const baseURL = process.env.CINEBOX_TEST_URL || 'http://localhost:8080';
    const page = await browser.newPage({ baseURL });
    const tag = 'QA ' + randomUUID();
    let reviewId;
    let listId;
    try {
        await page.goto('/');
        await page.locator('#search').fill('Inception');
        await page.getByRole('button', { name: 'Buscar', exact: true }).click();
        await page.locator('#catalog h2').filter({ hasText: /^Inception$/ }).waitFor();
        await page.locator('#catalog').getByRole('button', { name: 'Ver ficha' }).click();
        const review = page.locator('#review-form');
        await review.locator('select[name="usuId"]').selectOption('1');
        await review.getByLabel('Comentario').fill(tag);
        const createdReview = page.waitForResponse(response =>
            response.url().endsWith('/reviews') && response.request().method() === 'POST');
        await review.getByRole('button', { name: 'Guardar reseña' }).click();
        const reviewResponse = await createdReview;
        assert.equal(reviewResponse.status(), 201);
        reviewId = (await reviewResponse.json()).reviewId;
        await page.getByText('Reseña guardada.').waitFor();
        await page.locator('#close-movie').click();
        await page.getByRole('link', { name: 'Listas', exact: true }).click();
        const list = page.locator('#list-form');
        await list.locator('select[name="usuId"]').selectOption('1');
        await list.locator('input[name="titulo"]').fill(tag);
        await list.locator('input[name="peliculasIds"]').fill('1, 2');
        const createdList = page.waitForResponse(response =>
            response.url().endsWith('/listas/completa') && response.request().method() === 'POST');
        await list.getByRole('button', { name: 'Guardar lista' }).click();
        const listResponse = await createdList;
        assert.equal(listResponse.status(), 201);
        listId = (await listResponse.json()).listaId;
        await page.locator('#list-status').getByText(/guardada con 2 películas/).waitFor();
        console.log('Búsqueda, reseña y lista verificadas en Chromium.');
    } finally {
        try {
            if (reviewId) await page.request.delete('/reviews/' + reviewId);
            if (listId) await page.request.delete('/listas/' + listId);
        } finally {
            await browser.close();
        }
    }
})().catch(error => {
    console.error(error);
    process.exitCode = 1;
});
