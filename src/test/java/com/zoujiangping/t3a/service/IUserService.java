package com.zoujiangping.t3a.service;


public interface IUserService {
   // void register(SysUser sysUser);
    void get(Integer a);

   static  void staticGet(Integer a){
       System.out.println("staticGet,a:"+a);
   };
}
