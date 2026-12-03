# PRG2104 Assignment 2 — Group 67

1. Dataset and Licence
   - Dataset 4: NYC Restaurant - Food Ordering & Delivery
   - Kaggle URL: https://www.kaggle.com/datasets/ahsan81/food-ordering-and-delivery-app-dataset
   - Licence: CC0: Public Domain
   - Description: Sample data from an online food ordering and delivery app for New York restaurants. Columns include order ID, customer ID, restaurant name, cuisine type, cost of the order, day of the week, rating, food preparation time, and delivery time.

2. Group Parameters (G=67)
   |Parameter|Computation|Value|
   |---------|-----------|-----|
   | N(Top-N size) | N = 3+(67 mod 5) | 5 |
   | AGG(Q2 aggregate) | 67 mod 3 = 1 | 1 -> median |
   | P(Q3 percentile cut) | P = 20+5x(67 mod 4) | 35 (top 35%) |
   | Q4 twist | 67 mod 4 | 3 -> buckets |

3. Group Members and Roles
   |Name|Student ID|Role|
   |-----|---------|----|
   | Ng Nicyang | 24000622 | Architect |
   | Ee Sheng Qin | 23061146 | Coder |
   | Choong Xin Yao | 23101710 | Documenter |


- data/dataset.csv is: the full downloaded file / a random sample of N records (delete one)
- Q4 interpretation (one sentence):

## How to run
sbt "run data/dataset.csv"
