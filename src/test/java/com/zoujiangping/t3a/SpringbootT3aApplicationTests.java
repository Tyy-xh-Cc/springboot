package com.zoujiangping.t3a;

import com.zoujiangping.t3a.system.domain.UserEntity;
import com.zoujiangping.t3a.service.IUserService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.Optional;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

@SpringBootTest
class SpringbootT3aApplicationTests {
//    @Test
//    void testNewInterface() {
//        //SysUser sysUser = SysUser.of(null,"8023","22@qq.com","12345678",true,false);
//        //// 匿名内部类
//        //new IUserService(){
//        //    @Override
//        //    public void register(SysUser sysUser) {
//        //        System.out.println("这是未实现的接口"+sysUser);
//        //    }
//        //}.register(sysUser);
//        //
//        // // Lambda
//        //((IUserService) (sysUser1)->System.out.println("这是未实现的接口"+sysUser1)).register(sysUser);
//    }

    @Test
    void testListForEach(){
        ArrayList<String> strings = new ArrayList<>();
        strings.add("8023");
        strings.add("9527");
        strings.add("8888");
       // 使用匿名内部类调用
        strings.forEach(new Consumer<String>(){
            @Override
            public void accept(String s){
                System.out.println(s);
            }
        });

        // 使用Lambda调用 简化遍历
        strings.forEach(s-> System.out.println(s));

        // 使用lambda 方法引用简化 遍历
        strings.forEach(System.out::println);

    }

    @Test
    void  testStreamSum(){
        Stream<Integer> integerStream = Stream.of(10, 20, 30, 50);
        Optional<Integer> reduce = integerStream.reduce(new BinaryOperator<Integer>() {
            @Override
            public Integer apply(Integer a1, Integer a2) {
                return a1 + a2;
            }
        });
        System.out.println(reduce.get());

        Optional<Integer> reduce2 = integerStream.reduce((a1, a2) -> a1 + a2);

        // 如果流为空，默认返回 0
        int result = integerStream.reduce(Integer::sum).orElse(0);

        // 0 是初始值，Integer::sum 是累加规则
        int result2 = integerStream.reduce(0, Integer::sum);
    }

    @Test
    void testStreamFilter(){
        ArrayList<UserEntity> userList = new ArrayList<>();
        userList.add(UserEntity.of("8023",8));
        userList.add(UserEntity.of("9527",6));
        userList.add(UserEntity.of("6666",22));
        userList.add(UserEntity.of("8888",15));
        userList.add(UserEntity.of("8023",19));
        Stream<UserEntity> stream= userList.stream();
        stream.filter(new Predicate<UserEntity>(){
            @Override
            public boolean test(UserEntity userEntity){
                return "8023".equals(userEntity.getUsername())&& userEntity.getAge()>18;
            }
        }).forEach(userEntity -> System.out.println(userEntity));

       // Lambda
        stream.filter(userEntity -> "8023".equals(userEntity.getUsername())&& userEntity.getAge()>18)
              .forEach(System.out::println);

    }

    @Test
    void testStreamLimit(){
        ArrayList<UserEntity> userList = new ArrayList<>();
        userList.add(UserEntity.of("8023",8));
        userList.add(UserEntity.of("9527",6));
        userList.add(UserEntity.of("6666",22));
        userList.add(UserEntity.of("8888",15));
        userList.add(UserEntity.of("8023",19));
        Stream<UserEntity> stream= userList.stream();
        // mysql limit(0,2) 取前2条数据
        stream.limit(2).forEach(System.out::println);
        // 从第3条开始取2条,注意顺序，先skip 后limit
        stream.skip(3).limit(2).forEach(System.out::println);
    }

    @Test
    void testStreamSort(){
        ArrayList<UserEntity> userList = new ArrayList<>();
        userList.add(UserEntity.of("8023",8));
        userList.add(UserEntity.of("9527",6));
        userList.add(UserEntity.of("6666",22));
        userList.add(UserEntity.of("8888",15));
        userList.add(UserEntity.of("8023",19));
        Stream<UserEntity> stream= userList.stream();
        // 升序排序
        stream.sorted((o1,o2)->o1.getAge()-o2.getAge()).forEach(System.out::println);
        // 降序排序
        stream.sorted((o1,o2)->o2.getAge()-o1.getAge()).forEach(System.out::println);
    }

    @Test
    void testStreamMix(){
        ArrayList<UserEntity> userList = new ArrayList<>();
        userList.add(UserEntity.of("8023",8));
        userList.add(UserEntity.of("9527",6));
        userList.add(UserEntity.of("6666",22));
        userList.add(UserEntity.of("8888",15));
        userList.add(UserEntity.of("8023",19));
        userList.add(UserEntity.of("8023",39));
        userList.add(UserEntity.of("8023",9));
        Stream<UserEntity> stream= userList.stream();
        // 对数据流的数据 实现降序排列 ，且名称包含8023 ，获取前2条
        // 通常建议 “先过滤 (filter)，后处理 (sorted/map)”
        // 获取后2条 则需要先skip
        stream.filter(userEntity -> "8023".equals(userEntity.getUsername()))
        .sorted((o1,o2)->o2.getAge()-o1.getAge())
        .limit(2)
        .forEach(System.out::println);
    }


    @Test
    void testStaticFunction() {
        // 1. 匿名内部类
        IUserService service = new IUserService() {
            @Override
            public void get(Integer a) {
                System.out.println("get,a:" + a);
            }
        };
        service.get(1);

        // 在Lambda表达中方法 体直接引入方法
        IUserService service2 =(a)->{IUserService.staticGet(a);};
        service2.get(2);

        IUserService service3 = IUserService::staticGet;
        service3.get(2);
    }

}
