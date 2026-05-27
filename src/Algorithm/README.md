# 模型

## nnU-Net

略

## RadiomicsML

### 推理

需要保证在 `./RadiomicsML/input` 文件夹下将 **CT** 和 **CT MASK** 文件放置好，后生成一个表头为 **image_path** 和 **mask_path** 的表头，并将路径按行存储，详细存储方式参考 `input` 文件夹。最后制订好推理结果的excel文件存放地址即可，命令参考如下：

```python
python ./infer.py --input_excel /home/huangdn/health_platform/src/Algorithm/RadiomicsML/input/infer.xlsx --output_excel /home/huangdn/health_platform/src/Algorithm/RadiomicsML/infer_result.xlsx
```





