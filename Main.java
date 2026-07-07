QA Assignment Manual QA (Hotel Recommendation System: “10 Better & Cheaper Hotels”)

Part 1A – Test Design (20 Test Scenarios)
1. Verify cheaper hotel recommendation
Type: Functional
Preconditions - Selected hotel total = ₹21,000  & Candidate = ₹20,000 
Steps - Select hotel & View recommendations. 
Expected - Candidate appears.

2. Hotel with equal price 
Boundary
Setup - Selected = ₹21,000 & Candidate = ₹21,000
Expected - Should NOT appear because rule is strictly less than.

3. Hotel ₹1 cheaper 
Boundary
Setup - Selected = ₹21,000 & Candidate = ₹20,999
Expected - Should appear if all other rules pass.
	
4. Hotel ₹1 costlier 
Boundary
Candidate = ₹21,001
Expected - Excluded.

5. Distance exactly 5 km 
Boundary
Distance = 5.0 km
Expected - Included.

6. Distance 5.01 km 
Boundary
Distance = 5.01 km
Expected - Excluded.

7. Inventory = 1
Boundary
Available rooms = 1
Expected - Included.

8. Inventory = 0
Boundary
Inventory available = 0
Expected - Excluded.

9. Candidate score equal to selected
Boundary
Score = Selected Score
Expected - Excluded because rule is greater than.

10. Candidate score 0.01 higher 
Boundary
Candidate Score = Selected +0.01
Expected - Included.

11. Inactive hotel
Negative
Hotel status = inactive
Expected - Excluded.

12. Same hotel selected
Negative
Candidate hotel id == selected hotel id
Expected - Excluded.

13. Missing review score
Negative
Review score = NULL
Expected - Handled gracefully according to business rule.

14. Missing star rating
Negative
Star rating missing
Expected - No application crash.

15. Invalid negative price
Negative
Price = -₹500
Expected - Hotel rejected.

16. Unsupported currency
Negative
Currency = Euro
Expected - Currency converted or hotel excluded.

17. Ranking by Score Delta
Ranking
Hotel A delta=1.5
Hotel B delta=0.8
Expected - A ranked above B.

18. Ranking by Total Price
Ranking
Equal score delta
Hotel A=₹18,000
Hotel B=₹18,500
Expected - A ranked higher.

19. Ranking by Distance
Ranking
Equal score
Equal price
Distance
A=1 km
B=2 km
Expected - A ranked higher.

20. Ranking by Review Count
Ranking
Equal score
Equal price
Equal distance
A reviews=500
B reviews=300
Expected - A ranked higher.

Data Correctness Scenarios
Covered by
1 Price calculation 
2 Currency conversion
3 Missing amenities 
4 Invalid review score & price 

Part 1B – Clarifying Questions (8)
1 If two hotels have identical ranking values, what is the final tie-breaker? 
2 How is Amenity Match % calculated? 
3 Should currency be converted before price comparison? 
4 What should happen if review score is missing? 
5 What happens if review count is zero? 
6 How fresh must inventory data be? 
7 Are taxes included in total price comparison? 
8 If locality matches but distance exceeds 5 km, which rule takes priority? 

Part 1C – Find Bugs
Selected Hotel
₹21,000
4★
8.3

Bug 1
Rank 3
Distance = 5.8 km
Rule
Distance must be <=5 km
❌ Invalid recommendation

Bug 2
Rank 4
Review score = 10.8
Review score exceeds maximum 10
❌ Invalid data

Bug 3
Rank 5
Price ₹22,400
Selected ₹21,000
Recommendation tag = "Cheaper"
Actually more expensive.
❌ Wrong recommendation

Bug 4
Rank 6
Currency is $
Others are ₹
Mixed currency comparison
❌ Currency inconsistency

Bug 5
Rank 9
Orbit Executive Stay
Duplicate of Rank 1
❌ Duplicate recommendation

Bug 6
Rank 10
Selected hotel shown in recommendations
Rule says exclude selected hotel.
❌ Invalid

Bug 7
Rank 7
3-star hotel
Need score calculation to prove "better".
Recommendation may violate better-score rule.

Bug 8
Why tags not aligned with rules
Examples - Breakfast Included
Includes Breakfast
These are amenities—not recommendation reasons based on cheaper/better criteria.

Part 2 – Playwright Automation
playwright.config.ts

import {defineConfig} from '@playwright/test';
export default defineConfig({
  use: {
    headless: true,
    baseURL:
'https://claude.ai/public/artifacts/1e02a9a5-4f20-4f19-a7ba-6c3f16c6eab9'
  }
});

Test 1
tests/delayed-button.spec.ts

import { test, expect } from '@playwright/test';
test('Delayed Button Flow', async ({ page }) => {
  await page.goto('/');
  await page.getByText('Timing Challenges').click();
  await page.getByRole('button',{name:'Start Process'}).click();
  const confirm = page.getByRole('button',{name:'Confirm Action'});
  await expect(confirm).toBeEnabled();
  await confirm.click();
  await expect(page.getByText(/success/i)).toBeVisible();
});

Test 2
lazy-list.spec.ts

import { test, expect } from '@playwright/test';
test('Lazy List', async ({ page }) => {
await page.goto('/');
await page.getByText('Timing Challenges').click();
for(let i=0;i<3;i++){
 await page.getByRole('button',{name:'Load More Items'}).click();
 await expect(page.locator('.loading')).toBeHidden();
}
const items=page.locator('.list-item');
await expect(items).toHaveCount(15);
await expect(page.locator("text=active")).toHaveCountGreaterThan(0);
await expect(page.locator("text=pending")).toHaveCountGreaterThan(0);
});

Test 3
dynamic-ids.spec.ts

import { test, expect } from '@playwright/test';
test('Dynamic IDs', async ({ page }) => {
await page.goto('/');
await page.getByText('Flaky Selectors').click();
await page.getByRole('button',{name:'Regenerate All IDs'}).click();
await page.getByText('Beta').click();
await expect(page.getByText('Beta')).toHaveClass(/selected/);
});

Test 4
conditional-render.spec.ts

import { test, expect } from '@playwright/test';
test('Conditional Login', async ({ page }) => {
await page.goto('/');
await page.getByText('Flaky Selectors').click();
await page.getByRole('button',{name:'Admin User'}).click();
await expect(page.getByText('Admin Panel')).toBeVisible();
await expect(page.getByText('Standard Panel')).toBeHidden();
await page.getByRole('button',{name:'Logout'}).click();
await page.getByRole('button',{name:'Standard User'}).click();
await expect(page.getByText('Standard Panel')).toBeVisible();
await expect(page.getByText('Admin Panel')).toBeHidden();
});

Test 5
modal-flow.spec.ts

import { test, expect } from '@playwright/test';
test('Modal Flow', async ({ page }) => {
await page.goto('/');
await page.getByText('Responsive').click();
await page.getByRole('button',{name:'Open Modal'}).click();
await page.getByRole('button',{name:'Show Details'}).click();
await page.getByRole('button',{name:'Confirm'}).click();
await expect(page.getByRole('dialog')).toHaveCount(0);
await expect(page.getByText(/confirmed/i)).toBeVisible();
});

package.json

{
  "name": "hotel-playwright-assignment",
  "version": "1.0.0",
  "scripts": {
    "test": "playwright test"
  },
  "devDependencies": {
    "@playwright/test": "^1.54.0"
  }
}

Folder Structure

hotel-playwright-assignment/
│
├── package.json
├── playwright.config.ts
│
└── tests/
    ├── delayed-button.spec.ts
    ├── lazy-list.spec.ts
    ├── dynamic-ids.spec.ts
    ├── conditional-render.spec.ts
    └── modal-flow.spec.ts


 The Playwright code above follows the requested flow, but because I can't execute or inspect the linked application here, some selectors (such as .loading, .list-item, or button names) may need small adjustments to match the actual DOM. In an interview, I'd verify the application's HTML and update selectors to use stable locators (getByRole, getByLabel, getByTestId, etc.) while keeping the tests free of hardcoded waits.


