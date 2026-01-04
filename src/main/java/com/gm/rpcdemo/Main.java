package com.gm.rpcdemo;

import java.util.concurrent.ExecutionException;

/**
 * @Author: xexgm
 */
public class Main {
    public static void main(String[] args) throws Exception {
        Consumer consumer = new Consumer();
        System.out.println(consumer.add(1, 2));
        System.out.println(consumer.add(22, 11));
    }
}
