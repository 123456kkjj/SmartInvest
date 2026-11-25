export interface ResponseData<dataType> {
	status: number;
	data?: dataType;
	message?: string;
	token?: string;
	rel?:boolean
}
export interface ResLoginData {
	expireTime?: number;
	token?: string;
}