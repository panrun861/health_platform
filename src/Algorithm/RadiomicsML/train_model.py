# -*- coding: utf-8 -*-
# @Time    : 2025/4/21 21:05
# @Author  : D.N. Huang
# @Email   : CarlCypress@yeah.net
# @FileName: train_model.py
# @Project : health_platform
import os
import joblib
import argparse
import numpy as np
import pandas as pd
from sklearn.svm import SVC
from datetime import datetime
from sklearn.neighbors import KNeighborsClassifier
from sklearn.ensemble import RandomForestClassifier
from sklearn.linear_model import LogisticRegression
from sklearn.model_selection import train_test_split
from sklearn.naive_bayes import GaussianNB, BernoulliNB, MultinomialNB
from sklearn.metrics import confusion_matrix, accuracy_score, roc_auc_score, f1_score


def calculate_metrics(y_true, y_pred):
    cm = confusion_matrix(y_true, y_pred)
    # True Positive (TP), False Positive (FP), False Negative (FN), True Negative (TN)
    TN, FP, FN, TP = cm.ravel()
    # Accuracy
    accuracy = accuracy_score(y_true, y_pred)
    # Sensitivity (Recall)
    sensitivity = TP / (TP + FN)  # TP / (TP + FN)
    # Specificity
    specificity = TN / (TN + FP)  # TN / (TN + FP)
    # Positive Predictive Value (PPV)
    ppv = TP / (TP + FP)  # TP / (TP + FP)
    # Negative Predictive Value (NPV)
    npv = TN / (TN + FN)  # TN / (TN + FN)
    # F1 Score
    f1 = f1_score(y_true, y_pred)
    # AUC
    auc = roc_auc_score(y_true, y_pred)
    return accuracy, sensitivity, specificity, ppv, npv, f1, auc


def train(args):
    table = pd.read_excel(args.input_excel)
    X_columns, y_columns = table.columns[3:], ['cancer']
    X, y = table[X_columns], table[y_columns]
    rf = RandomForestClassifier(n_estimators=100)
    rf.fit(X, y.values.ravel())
    y_pred_rf = rf.predict(X)
    accuracy, sensitivity, specificity, ppv, npv, f1, auc = calculate_metrics(y, y_pred_rf)
    # print("Random Forest Metrics:")
    # print(f"Accuracy: {accuracy:.4f}")
    # print(f"Sensitivity: {sensitivity:.4f}")
    # print(f"Specificity: {specificity:.4f}")
    # print(f"PPV: {ppv:.4f}")
    # print(f"NPV: {npv:.4f}")
    # print(f"F1 Score: {f1:.4f}")
    # print(f"AUC: {auc:.4f}")
    now = datetime.now()
    model_name = f"Random_Forest_{now.year}{now.month:02d}{now.day:02d}{now.hour:02d}{now.minute:02d}{now.second:02d}.pkl"
    model_save_path = os.path.join(args.output_dir, model_name)
    joblib.dump(rf, model_save_path)
    print(f"Model saved to {model_save_path}")
    pass


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description="Training radiomics ML model")
    parser.add_argument("--input_excel", type=str, default="/home/huangdn/health_platform/src/Algorithm/RadiomicsML/radiomics_features.xlsx", help="Train Excel file path.")
    parser.add_argument("--output_dir", type=str, default="/home/huangdn/health_platform/src/Algorithm/RadiomicsML", help="Output weight file dir path.")
    # parser.add_argument("--input_excel", type=str, required=True, help="Train Excel file path.")
    # parser.add_argument("--output_dir", type=str, required=True, help="Output weight file path.")
    args = parser.parse_args()
    train(args)

