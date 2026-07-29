import {expect, test} from '@playwright/test';

test.beforeEach(async ({page}) => {
    await page.route('**/v1/stats/summary', (route) =>
        route.fulfill({
            json: {
                totalCount: 1,
                averageAge: 36,
                genderDistribution: {female: 1},
            },
        }),
    );
    await page.route('**/v1/patients?**', (route) =>
        route.fulfill({
            json: {
                patients: [
                    {
                        id: 'p1',
                        firstName: 'Ada',
                        lastName: 'Lovelace',
                        age: 36,
                        gender: 'female',
                    },
                ],
                totalCount: 1,
                page: 1,
                pageSize: 10,
            },
        }),
    );
    await page.route('**/v1/patients/p1', (route) =>
        route.fulfill({
            json: {
                id: 'p1',
                firstName: 'Ada',
                lastName: 'Lovelace',
                age: 36,
                gender: 'female',
            },
        }),
    );
});

test('dashboard to patient detail portfolio flow', async ({page}) => {
    await page.goto('/');

    await expect(page.getByRole('heading', {name: 'Dashboard'})).toBeVisible();

    await page.goto('/search');
    await expect(page.getByText('Ada Lovelace')).toBeVisible();

    await page.getByRole('link', {name: 'View'}).click();
    await expect(page.getByRole('heading', {name: 'Patient Detail'})).toBeVisible();
    await expect(page.getByText('Ada Lovelace')).toBeVisible();
});
