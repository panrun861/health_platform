# -*- coding: utf-8 -*-
# @Time    : 2025/4/22 09:55
# @Author  : D.N. Huang
# @Email   : CarlCypress@yeah.net
# @FileName: infer.py
# @Project : health_platform
import os
import logging
import argparse
import joblib
import numpy as np
import pandas as pd
from radiomics import featureextractor


def extrat_features(excel_path, param_path):
    try:
        table = pd.read_excel(excel_path)
        flists = table.T  # 转置表格
    except Exception:
        print('Failed to load Excel file')
        return None
    if os.path.isfile(param_path):
        extractor = featureextractor.RadiomicsFeatureExtractor(param_path)
    else:
        print(f"Params file {param_path} not found!")
        return None

    results = pd.DataFrame()
    # 遍历每个患者
    for entry in flists:
        try:
            imageFilepath = flists[entry]['image_path']
            maskFilepath = flists[entry]['mask_path']

            if not os.path.isfile(imageFilepath) or not os.path.isfile(maskFilepath):
                print(f"Invalid paths for {entry}: {imageFilepath}, {maskFilepath}")
                continue

            # 提取特征
            featureVector = flists[entry]  # 使用pandas的Series
            featureVector['image_path'] = os.path.basename(imageFilepath)
            featureVector['mask_path'] = os.path.basename(maskFilepath)

            result = pd.Series(extractor.execute(imageFilepath, maskFilepath))
            featureVector = pd.concat([featureVector, result], ignore_index=False)

            # 为该患者设置名称，并将特征添加到results DataFrame中
            featureVector.name = entry
            results = results.join(featureVector, how='outer')

        except Exception:
            print(f"Feature extraction failed for {entry}")
    return results.T


def infer(args):
    results = extrat_features(args.input_excel, args.params)
    with open(args.features_list, 'r') as f:
        loaded_list = f.read().splitlines()
    X = results[loaded_list]
    model = joblib.load(args.input_model)
    y_pred = model.predict(X)
    result_excel = pd.read_excel(args.input_excel)
    result_excel['cancer'] = y_pred
    result_excel.to_excel(args.output_excel)
    pass


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description="Use the radiomics ML model for inference")
    parser.add_argument("--input_excel", type=str,
                        required=True,
                        # default="/home/huangdn/health_platform/src/Algorithm/RadiomicsML/input/infer.xlsx",
                        help="Infer Excel file path.")
    parser.add_argument("--input_model", type=str,
                        default="/home/huangdn/health_platform/src/Algorithm/RadiomicsML/Random_Forest_20250422073349.pkl",
                        help="Output model file path.")
    parser.add_argument("--features_list", type=str,
                        default="/home/huangdn/health_platform/src/Algorithm/RadiomicsML/features_list.txt",
                        help="Output weight file dir path.")
    parser.add_argument("--params", type=str,
                        default="/home/huangdn/health_platform/src/Algorithm/RadiomicsML/Params.yaml",
                        help="Params file path.")
    parser.add_argument("--output_excel", type=str,
                        required=True,
                        # default="/home/huangdn/health_platform/src/Algorithm/RadiomicsML/infer_result.xlsx",
                        help="Inference results Excel file.")
    # # parser.add_argument("--input_excel", type=str, required=True, help="Train Excel file path.")
    # # parser.add_argument("--output_dir", type=str, required=True, help="Output weight file path.")
    # parser.add_argument("--params", type=str, default="/home/huangdn/health_platform/src/Algorithm/RadiomicsML/Params.yaml", help="Params file path.")
    # parser.add_argument("--log_path", type=str, default="/home/huangdn/health_platform/src/Algorithm/RadiomicsML/extract_radiomics_features.log", help="Logging file path.")
    args = parser.parse_args()
    infer(args)
