-- 10.15 修改belong_entity_code字段长度,解决保存数字线程时报错
ALTER TABLE KL_DT_MODELS.DIGITAL_THREAD_DEFINITION MODIFY belong_entity_code VARCHAR(200);
